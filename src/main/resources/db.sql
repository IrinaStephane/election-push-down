create database election_db;

create user election_db_manager with password '123456';

grant connect on database election_db to election_db_manager;

\c election_db

grant create on schema public to election_db_manager;

alter default privileges in schema public
    grant select, insert, update, delete on tables to election_db_manager;

alter default privileges in schema public
    grant usage, select, update on sequences to election_db_manager;