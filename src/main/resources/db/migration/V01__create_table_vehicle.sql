CREATE TABLE vehicle(
    id bigserial primary key,
    license_plate varchar(15) not null unique,
    type varchar(20) not null,
    make varchar(20) not null,
    model varchar(30) not null
);