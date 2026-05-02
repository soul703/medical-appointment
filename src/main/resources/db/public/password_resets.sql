create table password_resets
(
    id         bigserial
        primary key,
    created_at timestamp(6),
    expires_at timestamp(6) not null,
    token      varchar(100) not null
        constraint uk_j3in8q8o0ve0i34pyug2kgibh
            unique,
    used       boolean,
    user_id    bigint       not null
        constraint fkfy4ulhbvy3yguwnqqvts2iqqx
            references users
);

alter table password_resets
    owner to postgres;

