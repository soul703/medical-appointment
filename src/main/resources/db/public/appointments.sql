create table appointments
(
    id               bigserial
        primary key,
    appointment_code varchar(20) not null
        constraint uk_88w59a3uq8pvoxypr2ejldy0h
            unique,
    appointment_date date        not null,
    cancel_reason    varchar(500),
    cancelled_by     varchar(20)
        constraint appointments_cancelled_by_check
            check ((cancelled_by)::text = ANY
                   ((ARRAY ['PATIENT'::character varying, 'DOCTOR'::character varying, 'SYSTEM'::character varying])::text[])),
    created_at       timestamp(6),
    note             text,
    status           varchar(20) not null
        constraint appointments_status_check
            check ((status)::text = ANY
                   ((ARRAY ['PENDING'::character varying, 'CONFIRMED'::character varying, 'CANCELLED'::character varying, 'COMPLETED'::character varying, 'NO_SHOW'::character varying])::text[])),
    symptoms         text,
    time_slot        varchar(20) not null
        constraint appointments_time_slot_check
            check ((time_slot)::text = ANY
                   ((ARRAY ['SLOT_08_09'::character varying, 'SLOT_09_10'::character varying, 'SLOT_10_11'::character varying, 'SLOT_11_12'::character varying, 'SLOT_13_14'::character varying, 'SLOT_14_15'::character varying, 'SLOT_15_16'::character varying, 'SLOT_16_17'::character varying])::text[])),
    updated_at       timestamp(6),
    doctor_id        bigint      not null
        constraint fkmujeo4tymoo98cmf7uj3vsv76
            references doctors,
    patient_id       bigint      not null
        constraint fk8exap5wmg8kmb1g1rx3by21yt
            references patients,
    constraint uk_doctor_slot
        unique (doctor_id, appointment_date, time_slot)
);

alter table appointments
    owner to postgres;

