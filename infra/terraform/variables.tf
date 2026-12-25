variable "environnement" {
  type        = string
  default     = "dev"
  description = "Nom de l'environnement (dev, recette, prod)"

  validation {
    condition     = contains(["dev", "recette", "prod"], var.environnement)
    error_message = "L'environnement doit etre dev, recette ou prod."
  }
}

variable "ports_adminer" {
  type = map(number)
  default = {
    dev     = 8080
    recette = 8081
    prod    = 8082
  }
  description = "Ports Adminer par environnement"
}

variable "version_app" {
  type        = string
  default     = "1.0.0"
  description = "Tag de l'image BiblioTrack construite par Terraform"
}

variable "db_password" {
  type        = string
  sensitive   = true
  description = "Mot de passe PostgreSQL (fourni via TF_VAR_db_password)"
}