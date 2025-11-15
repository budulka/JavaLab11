INSERT INTO department (name, phone)
VALUES ('Administration', '380930001122'),
       ('Engineering',   '380671118822'),
       ('Logistics',     '380501112299'),
       ('Sales',         '380631234500'),
       ('Customer Care', '380991112200');


INSERT INTO worker (name, surname, position, department_id)
VALUES ('Mykhailo', 'Karpenko', 'Project Manager', 1),
       ('Iryna',    'Strelchenko', 'Backend Developer', 2),
       ('Taras',    'Lyashko', 'Logistician', 3),
       ('Yulia',    'Honchar', 'Sales Manager', 4),
       ('Bohdan',   'Rudenko', 'Support Specialist', 5),
       ('Anastasia','Danylova', 'Sales Assistant', 4),
       ('Oleksii',  'Zahorodnii', 'DevOps Engineer', 2);


INSERT INTO task (description, worker_id)
VALUES ('Prepare project documentation', 1),
       ('Implement API endpoint', 2),
       ('Schedule cargo shipment', 3),
       ('Prepare sales presentation', 4),
       ('Assist customer with account issue', 5),
       ('Update product promo materials', 6),
       ('Configure CI/CD pipeline', 7),
       ('Refactor outdated module', 2),
       ('Verify delivery chain', 3),
       ('Organize product demo call', 4);
