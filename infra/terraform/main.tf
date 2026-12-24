provider "docker" {}

resource "docker_network" "bibliotrack_net" {
  name = var.network_name
}

resource "docker_volume" "bibliotrack_data" {
  name = var.volume_name
}

resource "docker_image" "bibliotrack_api" {
  name         = "${var.dockerhub_user}/bibliotrack:${var.image_tag}"
  keep_locally = true
}

resource "docker_container" "bibliotrack_job" {
  name     = "bibliotrack-tf-demo"
  image    = docker_image.bibliotrack_api.image_id
  must_run = false

  networks_advanced {
    name = docker_network.bibliotrack_net.name
  }

  volumes {
    volume_name    = docker_volume.bibliotrack_data.name
    container_path = "/data"
  }
}

output "network_id" {
  value = docker_network.bibliotrack_net.id
}

output "volume_mountpoint" {
  value = docker_volume.bibliotrack_data.mountpoint
}