# PostgreSQL on OMV

This directory contains a Compose example and the standalone schema. The application never runs this SQL automatically.

## Deploy on OMV

1. Create a Compose stack in your OMV Compose interface and paste the contents of `compose.yaml`.
2. Set the stack environment using `.env.example` as a template. Choose a strong password. The local `.env` is ignored by Git and contains placeholders until you edit it.
3. Set `POSTGRES_DATA_PATH` to an absolute path on your OMV data disk, for example `/srv/dev-disk-by-uuid-XXXX/appdata/job-tracker/postgres`. Ensure the disk is mounted and Docker can write to the directory.
4. Deploy the stack. The host port 2412 maps to PostgreSQL port 5432. Restrict access to trusted LAN devices using your firewall.

If using the shell instead, put `compose.yaml` and a private `.env` in your chosen stack folder and run:

```sh
docker compose up -d --wait
```

The bind mount stores data in `POSTGRES_DATA_PATH`. The Compose stack directory can be elsewhere. On an existing data directory, PostgreSQL ignores initial user/password/database environment values. Use the existing credentials and compatible PostgreSQL major version.

## Create the schema

Install the PostgreSQL client (`psql`) on your computer, then run from the project root:

```sh
psql -h 192.168.2.100 -p 2412 -U jobtracker -d jobtracker -W -v ON_ERROR_STOP=1 -f database/schema.sql
```
Enter the database password when prompted. Adjust the host, user and database for your deployment. The schema script creates the table in an empty database. It is intended to run once. For an existing tracker database, back it up and inspect the existing schema before running any SQL. Do not drop the existing table.

Alternatively, run `psql` inside the container and paste the contents of `schema.sql` into its prompt.

Find your container name:
```sh
sudo docker ps
```
Then create the schema:
```sh
sudo docker exec -i postgres \
  psql -U jobtracker -d jobtracker \
  < database/schema.sql
```

Tips: connect to the database terminal
```sh
sudo docker exec -it postgres \
  psql -U jobtracker -d jobtracker
```
- `-d`is database name.

## Backup and restore

Run from the Compose stack directory with its environment configured:

```sh
docker compose exec -T postgres sh -c 'pg_dump -U "$POSTGRES_USER" -d jobtracker -Fc' > jobtracker.dump
```

Store backups securely. To restore into a separate empty database:

```sh
docker compose exec -T postgres sh -c 'createdb -U "$POSTGRES_USER" jobtracker_restore'
docker compose exec -T postgres sh -c 'pg_restore --exit-on-error -U "$POSTGRES_USER" -d jobtracker_restore' < jobtracker.dump
```

Point the app at the restored database using its Database settings page.

## Upgrade an existing tracker

Back up the database, stop the app, and run the following once from the project root before starting the updated app.

```sh
psql -h 192.168.2.100 -p 2412 -U jobtracker -d jobtracker -W -v ON_ERROR_STOP=1 -f database/upgrade-2026-12.sql
```

The script adds contact person, job ID and the status timestamp. Existing rows use their last update timestamp as the initial status timestamp because earlier status changes were not recorded. New installations can use `schema.sql` directly.
