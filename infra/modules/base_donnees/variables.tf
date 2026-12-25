variable "prefixe" {
  type        = string
  description = "Prefixe d'environnement et de projet"
}

variable "reseau" {
  type        = string
  description = "Nom du reseau Docker partage"
}

variable "mot_de_passe" {
  type        = string
  sensitive   = true
  description = "Mot de passe PostgreSQL"
}

variable "port_adminer" {
  type        = number
  description = "Port hote expose pour Adminer"
}