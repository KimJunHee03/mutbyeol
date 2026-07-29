# Mutbyeol Temporary Deployment Notes

This project now reads deployment secrets from environment variables first.
Do not commit real DB passwords into `WEB-INF/spring/db.properties`.

## Required environment variables

```powershell
setx MUTBYEOL_DB_URL "jdbc:postgresql://aws-1-ap-northeast-2.pooler.supabase.com:5432/postgres?sslmode=require"
setx MUTBYEOL_DB_USERNAME "postgres.sjiesqdpgttqnafugqtj"
setx MUTBYEOL_DB_PASSWORD "<supabase-db-password>"
setx MUTBYEOL_UPLOAD_ROOT "C:\mutbyeol\uploads"
```

Restart STS/Tomcat after setting `setx` values.

For Linux servers:

```bash
export MUTBYEOL_DB_URL='jdbc:postgresql://aws-1-ap-northeast-2.pooler.supabase.com:5432/postgres?sslmode=require'
export MUTBYEOL_DB_USERNAME='postgres.sjiesqdpgttqnafugqtj'
export MUTBYEOL_DB_PASSWORD='<supabase-db-password>'
export MUTBYEOL_UPLOAD_ROOT='/var/mutbyeol/uploads'
```

## Upload storage

If `MUTBYEOL_UPLOAD_ROOT` is set, record images are saved under:

```text
<MUTBYEOL_UPLOAD_ROOT>/records
```

The app serves them through:

```text
/uploads/records/{fileName}
```

If the variable is not set, the app falls back to the old webapp path:

```text
/resources/uploads/records
```

The external upload path is safer for deployment because redeploying the WAR does not remove uploaded files.

## Before opening the server publicly

- Rotate the Supabase DB password that was previously stored in the project file.
- Set the environment variables on the server, not in source code.
- Build a WAR with `mvn clean package`.
- Deploy the WAR to Tomcat.
- Keep the app behind HTTPS before real users enter real data.
