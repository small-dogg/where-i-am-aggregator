CREATE TABLE aggregated_user_location
(
    seq       bigserial primary key,
    user_seq  bigint        not null,
    latitude  numeric(9, 6) not null,
    longitude numeric(9, 6) not null,
    start_date_time timestamp with time zone not null,
    end_date_time timestamp with time zone not null
);

CREATE INDEX aggregated_user_location_user_seq_start_date_time_end_date_time_idx ON aggregated_user_location (user_seq, start_date_time, end_date_time);
