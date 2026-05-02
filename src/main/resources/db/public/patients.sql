create table patients
(
    id            bigint       not null
        primary key
        constraint fkn8xphvlp05nd3ydg0p1rbdaom
            references users,
    address       varchar(500),
    avatar_url    varchar(500),
    date_of_birth date,
    full_name     varchar(100) not null,
    gender        varchar(10)
        constraint patients_gender_check
            check ((gender)::text = ANY
                   ((ARRAY ['MALE'::character varying, 'FEMALE'::character varying, 'OTHER'::character varying])::text[])),
    phone         varchar(20)
);

alter table patients
    owner to postgres;

