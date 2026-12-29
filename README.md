# Assignment 3 - Multithreading in Networking

Multi-client Knock Knock server with a registration protocol and CSV backups.

```
javac -encoding utf-8 -d out src/exe3KnockKnock/*.java
java -cp out exe3KnockKnock.KnockKnockServer
java -cp out exe3KnockKnock.KnockKnockClient        # Knock Knock (port 4444)
java -cp out exe3KnockKnock.KnockKnockClient 4445   # registration (port 4445)
```

The `backup_*.csv` files were created by a demo run. All usernames and passwords in them are fictitious.
