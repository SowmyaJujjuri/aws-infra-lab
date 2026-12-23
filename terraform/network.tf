resource "aws_vpc" "lab" {
  cidr_block = "10.0.0.0/16"
  enable_dns_hostnames = true
  enable_dns_support = true

  tags = {
    Name = "aws-infra-lab"
  }
}

resource "aws_internet_gateway" "gw" {
  vpc_id = aws_vpc.lab.id

  tags = {
    Name = "lab-internet-gateway"
  }
}

resource "aws_subnet" "primary-private" {
  vpc_id     = aws_vpc.lab.id
  cidr_block = "10.0.1.0/24"
  availability_zone = data.aws_availability_zones.available.names[0]

  tags = {
    Name = "primary-private"
  }
}

resource "aws_subnet" "secondary-private" {
  vpc_id     = aws_vpc.lab.id
  cidr_block = "10.0.2.0/24"
  availability_zone = data.aws_availability_zones.available.names[1]

  tags = {
    Name = "secondary-private"
  }
}

resource "aws_subnet" "primary-public" {
  vpc_id     = aws_vpc.lab.id
  cidr_block = "10.0.3.0/24"
  availability_zone = data.aws_availability_zones.available.names[0]
  map_public_ip_on_launch = true

  tags = {
    Name = "primary-public"
  }
}

resource "aws_subnet" "secondary-public" {
  vpc_id     = aws_vpc.lab.id
  cidr_block = "10.0.4.0/24"
  availability_zone = data.aws_availability_zones.available.names[1]
  map_public_ip_on_launch = true

  tags = {
    Name = "secondary-public"
  }
}

resource "aws_route_table" "r-table" {
  vpc_id = aws_vpc.lab.id

  route {
    cidr_block = "0.0.0.0/0"
    gateway_id = aws_internet_gateway.gw.id
  }

  tags = {
    Name = "lab-public-route-table"
  }
}

resource "aws_route_table" "r-table-private" {
  vpc_id = aws_vpc.lab.id

  route {
    cidr_block = "0.0.0.0/0"
    nat_gateway_id = aws_nat_gateway.nat-gw.id
  }
}

resource "aws_route_table_association" "primary-public-table" {
  subnet_id      = aws_subnet.primary-public.id
  route_table_id = aws_route_table.r-table.id
}

resource "aws_route_table_association" "secondary-public-table" {
  subnet_id      = aws_subnet.secondary-public.id
  route_table_id = aws_route_table.r-table.id
}

resource "aws_route_table_association" "primary-private-table" {
  subnet_id      = aws_subnet.primary-private.id
  route_table_id = aws_route_table.r-table-private.id
}

resource "aws_route_table_association" "secondary-private-table" {
  subnet_id      = aws_subnet.secondary-private.id
  route_table_id = aws_route_table.r-table-private.id
}

resource "aws_eip" "nat" {
  domain = "vpc"

  tags = {
    Name = "lab-nat-eip"
  }
}

resource "aws_nat_gateway" "nat-gw" {
  allocation_id = aws_eip.nat.id
  subnet_id     = aws_subnet.primary-public.id

  tags = {
    Name = "lab-nat-gateway"
  }
  depends_on = [aws_internet_gateway.gw]
}