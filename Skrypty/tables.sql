-- Schema of the "Firma" database (PostgreSQL 12+).
--
-- Usage (on an empty database):
--   createdb -U postgres Firma
--   psql -U postgres -d Firma -f tables.sql
--   psql -U postgres -d Firma -f insert_data.sql
--
-- The structure matches the JPA entities in org.entities. Hibernate runs with
-- hbm2ddl.auto=update, so it would also create missing tables/columns itself,
-- but it does not create the sequences' start values or the demo data.

SET client_encoding = 'UTF8';

BEGIN;

-- Sequence used by Hibernate for entities with @GeneratedValue(strategy = AUTO)
-- (user.id, task.task_id, supply.supply_id)
CREATE SEQUENCE public.hibernate_sequence
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;

CREATE TABLE public.departments (
    dep_id serial NOT NULL,
    name   text,
    CONSTRAINT departments_pkey PRIMARY KEY (dep_id)
);

-- "user" is a reserved word in PostgreSQL and must be quoted.
-- password holds a PBKDF2 hash (pbkdf2_sha256$iterations$salt$hash), never plain text.
CREATE TABLE public."user" (
    username     text    NOT NULL,
    password     text    NOT NULL,
    access_level integer NOT NULL,   -- 1 = worker, 2 = manager, 3 = administrator
    id           integer NOT NULL,
    CONSTRAINT user_pkey PRIMARY KEY (id)
);

CREATE TABLE public.employee (
    name    text    NOT NULL,
    surname text    NOT NULL,
    id      serial  NOT NULL,
    user_id integer NOT NULL,
    dep_id  integer,
    CONSTRAINT employee_pkey PRIMARY KEY (id),
    CONSTRAINT emptouser FOREIGN KEY (user_id) REFERENCES public."user" (id),
    CONSTRAINT "emp->dep" FOREIGN KEY (dep_id) REFERENCES public.departments (dep_id)
);

CREATE TABLE public.task (
    status   text,
    task_id  integer  NOT NULL,
    quantity smallint,
    done     smallint,
    name     text     NOT NULL,
    index    text     NOT NULL,
    piority  text,
    dep_id   integer  NOT NULL,
    CONSTRAINT "Task_pkey" PRIMARY KEY (task_id),
    CONSTRAINT task_dep FOREIGN KEY (dep_id) REFERENCES public.departments (dep_id)
);

CREATE TABLE public.suppliers (
    supplier_id  integer NOT NULL,
    company_name text    NOT NULL,
    CONSTRAINT suppliers_pkey PRIMARY KEY (supplier_id)
);

CREATE TABLE public.supply (
    supply_id          integer NOT NULL,
    metallic_materials integer NOT NULL,
    wooden_materials   integer NOT NULL,
    composites         integer NOT NULL,
    marble             integer NOT NULL,
    stone_materials    integer NOT NULL,
    name               text,
    CONSTRAINT supply_pkey PRIMARY KEY (supply_id)
);

COMMIT;
