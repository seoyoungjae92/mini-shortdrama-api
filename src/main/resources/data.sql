insert into series (id, title, description) values
    (1, '재벌집 막내 비서', '회귀한 비서의 복수극'),
    (2, '계약 결혼 100일', '100일 뒤 끝나는 결혼');

insert into episode (series_id, episode_no, title, duration_sec) values
    (1, 1, '돌아온 첫날', 95), (1, 2, '첫 번째 단서', 102), (1, 3, '들킨 정체', 88),
    (2, 1, '계약서', 90), (2, 2, '첫 동거', 97);

insert into watch_history (user_id, series_id, episode_id, position_sec, updated_at) values
    (1, 1, 1, 95, now()), (1, 1, 2, 40, now());
