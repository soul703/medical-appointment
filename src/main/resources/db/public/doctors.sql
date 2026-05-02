create table doctors
(
    id               bigint       not null
        primary key
        constraint fkgisys6qm9qflq8w4npdhxafne
            references users,
    avatar_url       varchar(500),
    biography        text,
    consultation_fee numeric(10, 2),
    experience_years integer,
    full_name        varchar(100) not null,
    phone            varchar(20),
    rating           numeric(3, 2),
    total_reviews    integer,
    specialty_id     bigint       not null
        constraint fkb4ymcpidvwfn4kybv4adfvxcm
            references specialties
);

alter table doctors
    owner to postgres;

