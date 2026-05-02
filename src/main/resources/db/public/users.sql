create table users
(
    id         bigserial
        primary key,
    created_at timestamp(6),
    email      varchar(100) not null
        constraint uk_6dotkott2kjsp8vw4d0m25fb7
            unique,
    password   varchar(100) not null,
    role       varchar(20)  not null
        constraint users_role_check
            check ((role)::text = ANY
                   ((ARRAY ['PATIENT'::character varying, 'DOCTOR'::character varying, 'ADMIN'::character varying])::text[])),
    status     varchar(20)  not null
        constraint users_status_check
            check ((status)::text = ANY
                   ((ARRAY ['ACTIVE'::character varying, 'LOCKED'::character varying, 'INACTIVE'::character varying])::text[])),
    updated_at timestamp(6)
);

alter table users
    owner to postgres;

