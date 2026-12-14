# Smart Bank (Servlet application)

This is a Java Servlet application. It uses `javax.servlet`, so deploy it to Apache Tomcat 9. Tomcat 10+ uses `jakarta.servlet` and will not run this source as-is.

## Requirements

- JDK 8 or later (JDK 17 is a good choice)
- Apache Tomcat 9
- Maven 3.8+
- Oracle XE reachable at `localhost:1522`, with the application tables and `TRAN_SEQ` sequence created

Tomcat provides the Servlet API. Maven includes the Oracle JDBC driver in the WAR.

## Configure the environment

Set these variables in the terminal that starts Tomcat:

```sh
export BANK_DB_URL='jdbc:oracle:thin:@//localhost:1522/XEPDB1'
export BANK_DB_USER='your_oracle_application_user'
export BANK_DB_PASSWORD='your_oracle_password'
export BANK_ADMIN_USER='admin'
export BANK_ADMIN_PASSWORD='choose_a_strong_password'
```

Use a least-privilege Oracle application user, not `SYSTEM`. The app expects a `CUSTOMER` table with `FNAME`, `LNAME`, `BDATE`, `USERID`, `PWORD`, `ACTNO`, `GENDER`, and `BALANCE` columns. The transfer/history features also use `TRANSACTION`, `COMPLAINT`, and the Oracle sequence `TRAN_SEQ`.

## Build and deploy

From the project directory:

```sh
mvn clean package
cp target/DemoBanking.war "$CATALINA_HOME/webapps/"
"$CATALINA_HOME/bin/catalina.sh" run
```

On Windows, set the environment variables in the same Command Prompt, copy the WAR into `%CATALINA_HOME%\webapps`, then run `%CATALINA_HOME%\bin\startup.bat`.

Open:

- `http://localhost:8080/DemoBanking/bankhomepage.html`
- `http://localhost:8080/DemoBanking/adminlogin.html` for customer record CRUD

The admin screen supports create, list/read, update, and delete. Deletion can be rejected by Oracle if transaction or complaint rows have foreign keys referencing the customer. Protect the admin credentials and run this demo only on a trusted local setup.

## Install Tomcat

Download the Tomcat 9 binary distribution from the [Apache Tomcat 9 downloads page](https://tomcat.apache.org/download-90.cgi). Install a JDK first and ensure `java -version` works. Tomcat 9 is the compatible major version for the project's `javax.servlet` imports.
