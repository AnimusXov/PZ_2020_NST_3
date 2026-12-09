-- Demo data for the "Firma" database.
-- Run after tables.sql:  psql -U postgres -d Firma -f insert_data.sql
--
-- Passwords are stored as PBKDF2-HMAC-SHA256 hashes (see org.utils.PasswordHasher).
-- The plain-text demo passwords are listed in README.md. They are for local
-- testing only - change them (Users window) before using the data anywhere else.

SET client_encoding = 'UTF8';

BEGIN;

INSERT INTO public.departments (dep_id, name) VALUES
    (1, 'Dział Technologii'),
    (2, 'Krajalnia'),
    (3, 'Ślusarnia'),
    (4, 'Prasy krawędziowe'),
    (5, 'Spawalnia'),
    (6, 'Lakiernia'),
    (7, 'Montaż'),
    (8, 'HR');

-- access_level: 1 = worker, 2 = manager, 3 = administrator
INSERT INTO public."user" (id, username, password, access_level) VALUES
    (176, 'Admin', 'pbkdf2_sha256$600000$ToLsjm8vb3LYTDAHUlbhGw==$rPBL46O7TGvcmOYvUSwBsHWXL4F0Rihtl1rJRYvDBmc=', 3),
    (177, 'Kierownik', 'pbkdf2_sha256$600000$Y2mnoPEChXolndljjF05Uw==$zq/vffHt6Vif3MF+/CxqEA9CtwgRR7mKFbI2UUnjlms=', 2),
    (178, 'Pracownik', 'pbkdf2_sha256$600000$GfbFP5BRG08Hj+G8Ign0rw==$LISET8cPRwPKFr6zQLyUzRY2HJnDQE1flZTmjPEysRw=', 1),
    (215, 'Pracownik2', 'pbkdf2_sha256$600000$Xr+c6FHxsgbKB6HdZ3JqkA==$pzK9eHlmvRMosXMVroW8p0z5ZnL6YnSoO1do5iv/jTU=', 1),
    (216, 'Pracownik3', 'pbkdf2_sha256$600000$Uzevajub1oScSUb1ca5QBw==$FyeJr7Fh4QDn4evbzGykdt+CyCDRb4wJbZNpgED+Cic=', 1),
    (217, 'Pracownik4', 'pbkdf2_sha256$600000$8vx1tuGmjJqZoJgg6kJ/yg==$ycQlOo1R2mHAZvdK29sfmX0RWtPzOs18TBb4I0vNY+U=', 1),
    (218, 'Pracownik5', 'pbkdf2_sha256$600000$RSyuQH21sFlbNyydl1iqng==$F7+O2bd/88/1IsdJ976I6veWz6neAZ7OQVFVrJJdoyA=', 1),
    (219, 'Kierownik2', 'pbkdf2_sha256$600000$PamaJK/5CkjjkEvVZqhYhQ==$P2bM3I2LQaj37rpiQAVDzemvtNDZrSYhMftNWlz5I/U=', 2),
    (220, 'Kierownik3', 'pbkdf2_sha256$600000$N30erWgt7ip1due84zc02A==$r2Gz/h4vnLjBvCPJGeBNoWKCI7985IxknxcB0loavzA=', 2);

INSERT INTO public.employee (id, name, surname, user_id, dep_id) VALUES
    (22, 'Jan', 'Kowalski', 176, 3),
    (23, 'Janusz', 'Nowak', 177, 1),
    (24, 'Paweł', 'Kamiński', 178, 3),
    (34, 'Marcin', 'Sienkiewicz', 215, 4),
    (35, 'Miłosz', 'Jankowski', 216, 5),
    (36, 'Mateusz', 'Kaźmierczak', 217, 6),
    (37, 'Jerzy', 'Karpiński', 218, 7),
    (38, 'Patrycja', 'Ostrowska', 219, 8),
    (39, 'Hubert', 'Wiśniewski', 220, 2);

INSERT INTO public.suppliers (supplier_id, company_name) VALUES
    (1, 'Tromp, Hudson and Wilkinson'),
    (2, 'Cruickshank Inc'),
    (3, 'Cremin, Lesch and Paucek'),
    (4, 'Windler, Roob and Oberbrunner'),
    (5, 'Bayer, Reinger and Koelpin'),
    (6, 'Flatley-McDermott'),
    (7, 'Carroll, Bernier and Langosh'),
    (8, 'Dibbert, Braun and Keeling'),
    (9, 'Waelchi and Sons'),
    (10, 'King Inc');

INSERT INTO public.supply (supply_id, metallic_materials, wooden_materials, composites, marble, stone_materials, name) VALUES
    (1, 304, 203, 164, 496, 490, '69WK'),
    (2, 266, 471, 131, 343, 91, '81OT'),
    (3, 311, 254, 479, 238, 322, '44NH'),
    (4, 292, 109, 245, 135, 354, '00HA'),
    (5, 332, 149, 85, 175, 142, '00YN'),
    (6, 103, 310, 240, 81, 356, '89GU'),
    (7, 177, 176, 449, 394, 364, '62ZU'),
    (8, 179, 59, 85, 95, 426, '10BQ'),
    (9, 473, 253, 205, 262, 122, '34EH'),
    (10, 107, 83, 429, 170, 142, '31ZK');

INSERT INTO public.task (status, task_id, quantity, done, name, index, piority, dep_id) VALUES
    ('W Realizacji', 1, 50, 40, 'Prawy/Lewy Bok Półki', '12.INVO.1120/15', 'Wysoki', 6),
    ('W Realizacji', 2, 50, 20, 'Skos', '46.INNPL.1137/56', 'Wysoki', 6),
    ('W Realizacji', 3, 30, 20, 'Blacha Rozpórki', '73.INNRC.1198/94', 'Średni', 3),
    ('W Realizacji', 4, 5, 1, 'Łącznik Ramy A', '47.INNMP.1177/57', 'Średni', 3),
    ('Oczekujący', 5, 230, 0, 'Łacznik Ramy B', '21.INNCP.1125/72', 'Niski', 4),
    ('Oczekujący', 6, 23, 11, 'Blacha Rozpórki', '94.INNKE.1116/90', 'Niski', 1),
    ('Oczekujący', 7, 22, 0, 'Rynienka Hydera', '32.INNQY.1131/62', 'Niski', 5),
    ('Oczekujący', 8, 15, 0, 'Element do reaktora termonuklearnego', '91.INNXL.1163/85', 'Niski', 2),
    ('Zakończony', 10, 65, 65, 'Skos', '56.INNCK.1146/56', 'Brak', 4);

-- Move the sequences past the ids inserted above
SELECT pg_catalog.setval('public.departments_dep_id_seq', (SELECT max(dep_id) FROM public.departments));
SELECT pg_catalog.setval('public.employee_id_seq', (SELECT max(id) FROM public.employee));
SELECT pg_catalog.setval('public.hibernate_sequence', 300);

COMMIT;
