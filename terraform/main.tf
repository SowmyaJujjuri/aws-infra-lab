terraform {
  required_providers {
    aws = {
      source = "hashicorp/aws"
    }
  }
}

provider "aws" {
  region = "us-east-2"
}

data "aws_availability_zones" "available" {
  state = "available"
}

resource "aws_vpc" "lab" {
  cidr_block = "10.0.0.0/16"

  tags = {
    Name = "aws-infra-lab"
  }
}

resource "aws_subnet" "main" {
  vpc_id     = aws_vpc.lab.id
  cidr_block = "10.0.1.0/24"
  availability_zone = data.aws_availability_zones.available.names[0]

  tags = {
    Name = "main"
  }
}

resource "aws_subnet" "secondary" {
  vpc_id     = aws_vpc.lab.id
  cidr_block = "10.0.2.0/24"
  availability_zone = data.aws_availability_zones.available.names[1]

  tags = {
    Name = "secondary"
  }
}

resource "aws_ecr_repository" "aws-infra-lab" {
  name                 = "aws-infra-lab-repo"
  image_tag_mutability = "IMMUTABLE"
}

