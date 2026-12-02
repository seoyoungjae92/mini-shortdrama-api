create table series (
    id          bigint auto_increment primary key,
    title       varchar(200)  not null,
    description varchar(1000)
);

create table episode (
    id           bigint auto_increment primary key,
    series_id    bigint       not null,
    episode_no   int          not null,
    title        varchar(200) not null,
    duration_sec int          not null,
    -- 회차 목록 조회(series_id = ? order by episode_no)를 이 인덱스 하나로 정렬 없이 처리
    constraint uk_episode_series_no unique (series_id, episode_no)
);

create table watch_history (
    id           bigint auto_increment primary key,
    user_id      bigint    not null,
    series_id    bigint    not null,
    episode_id   bigint    not null,
    position_sec int       not null,
    updated_at   timestamp not null,
    constraint uk_watch_user_episode unique (user_id, episode_id)
);
create index idx_watch_user_series on watch_history (user_id, series_id);
