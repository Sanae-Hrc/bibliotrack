# BiblioTrack

Application complète de gestion de prêts de livres (Java 17, PostgreSQL, Nginx, Docker Compose, CI/CD, Terraform).

## Installation et lancement (3 commandes vérifiées)

Depuis PowerShell, à la racine du projet :

1. Copier la configuration locale si elle n'existe pas déjà :

   ```powershell
   if (-not (Test-Path .env)) { Copy-Item .env.example .env }
   ```

2. Construire et démarrer l'application :

   ```powershell
   docker compose up -d --build
   ```

3. Vérifier la disponibilité de l'API :

   ```powershell
   curl.exe -fsS http://localhost:8000/api/sante
   ```

   Réponse attendue : `{"statut":"ok"}`.

L'interface est accessible sur [http://localhost:8000](http://localhost:8000) et le catalogue sur [http://localhost:8000/api/livres](http://localhost:8000/api/livres).
