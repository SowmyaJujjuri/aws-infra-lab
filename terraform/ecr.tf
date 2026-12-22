resource "aws_ecr_repository" "aws-infra-lab" {
  name                 = "aws-infra-lab-repo"
  image_tag_mutability = "IMMUTABLE"
}
