\getenv organization_password BOOKFLOW_ORGANIZATION_DB_PASSWORD
\getenv booking_password BOOKFLOW_BOOKING_DB_PASSWORD

CREATE ROLE bookflow_organization LOGIN PASSWORD :'organization_password';
CREATE ROLE bookflow_booking LOGIN PASSWORD :'booking_password';

CREATE DATABASE bookflow_organization OWNER bookflow_organization;
CREATE DATABASE bookflow_booking OWNER bookflow_booking;

-- Database owners retain access. PostgreSQL otherwise grants CONNECT to PUBLIC.
REVOKE CONNECT, TEMPORARY ON DATABASE bookflow_organization, bookflow_booking FROM PUBLIC;
REVOKE CONNECT ON DATABASE postgres, template1 FROM PUBLIC;
