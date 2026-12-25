locals {
  env     = terraform.workspace == "default" ? var.environnement : terraform.workspace
  prefixe = "${local.env}-bibliotrack"
}

resource "docker_network" "reseau" {
  name = "${local.prefixe}-net"
}

module "base_donnees" {
  source = "../modules/base_donnees"

  prefixe      = local.prefixe
  reseau       = docker_network.reseau.name
  mot_de_passe = var.db_password
  port_adminer = lookup(var.ports_adminer, local.env, 8080)
}

resource "docker_image" "bibliotrack" {
  name         = "bibliotrack-api:${var.version_app}"
  keep_locally = true

  build {
    context = "${path.module}/../.."
  }
}

resource "docker_container" "bibliotrack" {
  name     = "${local.prefixe}-app"
  image    = docker_image.bibliotrack.image_id
  must_run = false
  attach   = true
  logs     = true

  env = [
    "DB_HOST=db",
    "DB_NAME=bibliotrack",
  ]

  networks_advanced {
    name = docker_network.reseau.name
  }

  depends_on = [module.base_donnees]
}