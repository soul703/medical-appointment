create table specialties
(
    id          bigserial
        primary key,
    description varchar(500),
    icon_url    varchar(500),
    name        varchar(100) not null
        constraint uk_bhb8s9o5hv30lkbidtod9cixc
            unique
);

alter table specialties
    owner to postgres;

