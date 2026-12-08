create extension if not exists pgcrypto;

create table if not exists public.playlists (
    id text primary key,
    shelf_title text not null,
    title text not null,
    artist text not null,
    thumbnail_url text not null,
    video_id text,
    sort_order int default 0
);

create index if not exists idx_playlists_shelf_sort
    on public.playlists (shelf_title, sort_order);

create table if not exists public.favorites (
    id uuid primary key default gen_random_uuid(),
    user_id text not null,
    track_id text not null,
    title text not null,
    artist text not null,
    thumbnail_url text not null,
    video_id text,
    created_at timestamptz default now(),
    unique (user_id, track_id)
);

create index if not exists idx_favorites_user_created
    on public.favorites (user_id, created_at desc);
