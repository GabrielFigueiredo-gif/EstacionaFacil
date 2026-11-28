CREATE TABLE stay(
    ticket bigserial primary key,

    observation varchar(200),
    status varchar(20) not null ,

    date_start timestamp not null ,
    date_end timestamp,

    kwh_consumed numeric(10,2),
    cost_parking numeric(10,2),
    cost_charging numeric(10,2),
    amount_paid numeric(10,2),

    id_vehicle bigint not null references vehicle(id),
    id_vacancy bigint not null references vacancy(id)
);
-- Garante no máximo uma permanência ATIVA por veículo e por vaga, mesmo em requisições simultâneas.
CREATE UNIQUE INDEX ux_stay_active_vehicle ON stay (id_vehicle) WHERE status = 'ATIVA';
CREATE UNIQUE INDEX ux_stay_active_vacancy ON stay (id_vacancy) WHERE status = 'ATIVA';
