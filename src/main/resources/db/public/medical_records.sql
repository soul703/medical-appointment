create table medical_records
(
    id             bigserial
        primary key,
    created_at     timestamp(6),
    diagnosis      text   not null,
    doctor_note    text,
    follow_up_date date,
    prescription   text,
    updated_at     timestamp(6),
    appointment_id bigint not null
        constraint uk_2nyonrbplqq716buy7u4ghmt8
            unique
        constraint fkifeec8p5v06rt258odelw8s7j
            references appointments
);

alter table medical_records
    owner to postgres;

