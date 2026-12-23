variable "dockerhub_user" {
  type        = string
  description = "Identifiant Docker Hub pour l'image BiblioTrack"
}

variable "image_tag" {
  type        = string
  default     = "1.0"
  description = "Tag de l'image BiblioTrack"
}

variable "network_name" {
  type        = string
  default     = "bibliotrack_tf_net"
  description = "Nom du reseau Docker gere par Terraform"
}

variable "volume_name" {
  type        = string
  default     = "bibliotrack_tf_data"
  description = "Nom du volume Docker gere par Terraform"
}