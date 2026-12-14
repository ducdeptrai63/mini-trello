# Mini Trello - A task management application.

## Run locally

### Prerequisites

- Docker
- Docker Compose

### Start PostgreSQL

Start the PostgreSQL database:

```bash
docker compose up -d
```

Check the database status:

```bash
docker compose ps
```

Wait until the PostgreSQL service reports `healthy`.

### Database connection

| Setting | Value |
|---|---|
| Host | localhost |
| Port | 5432 |
| Database | minitrello |
| Username | minitrello |
| Password | minitrello |

### Stop PostgreSQL

```bash
docker compose down
```

The database data is persisted in a Docker named volume and will survive container restarts and recreation.
