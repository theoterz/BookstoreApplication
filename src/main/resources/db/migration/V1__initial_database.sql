create table if not exists public.genres
(
    genre_id serial
    primary key,
    name     varchar(255)
    constraint uk_pe1a9woik1k97l87cieguyhh4
    unique
    );

alter table public.genres
    owner to "bookstoreApplication";

create table if not exists public.books
(
    book_id          serial
    primary key,
    author           varchar(255)     not null,
    available        boolean,
    description      varchar(255),
    isbn             varchar(255)     not null
    constraint uk_kibbepcitr0a3cpk3rfr7nihn
    unique,
    price            double precision not null,
    publication_year date,
    publisher        varchar(255),
    title            varchar(255)     not null,
    genre_id         integer
    constraint fk9hsvoalyniowgt8fbufidqj3x
    references public.genres
    );

alter table public.books
    owner to "bookstoreApplication";

create table if not exists public.users
(
    user_id  serial
    primary key,
    email    varchar(255) not null
    constraint uk_6dotkott2kjsp8vw4d0m25fb7
    unique,
    password varchar(255) not null,
    role     smallint     not null
    constraint users_role_check
    check ((role >= 0) AND (role <= 1)),
    username varchar(255) not null
    );

alter table public.users
    owner to "bookstoreApplication";

create table if not exists public.carts
(
    cart_id    serial
    primary key,
    created_at date,
    user_id    integer
    constraint uk_64t7ox312pqal3p7fg9o503c2
    unique
    constraint fkb5o626f86h46m4s7ms6ginnop
    references public.users
    on delete cascade
);

alter table public.carts
    owner to "bookstoreApplication";

create table if not exists public.cart_items
(
    cart_item_id serial
    primary key,
    quantity     integer,
    total_price  double precision,
    book_id      integer
    constraint fkhiu1jw80o45wfiw5tgok1xpkl
    references public.books
    on delete cascade,
    cart_id      integer
    constraint fkpcttvuq4mxppo8sxggjtn5i2c
    references public.carts
    on delete cascade,
    constraint uk32qkiv4vc2kioaiba3ksj9kdi
    unique (cart_id, book_id)
    );

alter table public.cart_items
    owner to "bookstoreApplication";

create table if not exists public.orders
(
    order_id         serial
    primary key,
    billing_address  varchar(255),
    order_date       date,
    shipping_address varchar(255),
    status           smallint
    constraint orders_status_check
    check ((status >= 0) AND (status <= 2)),
    total_price      double precision,
    user_id          integer
    constraint fk32ql8ubntj5uh44ph9659tiih
    references public.users
    on delete set null
    );

alter table public.orders
    owner to "bookstoreApplication";

create table if not exists public.order_items
(
    order_item_id serial
    primary key,
    quantity      integer,
    total_price   double precision,
    book_id       integer
    constraint fki4ptndslo2pyfp9r1x0eulh9g
    references public.books
    on delete set null,
    order_id      integer
    constraint fkbioxgbv59vetrxe0ejfubep1w
    references public.orders
    on delete cascade
);

alter table public.order_items
    owner to "bookstoreApplication";

create table if not exists public.user_favorite_books
(
    user_id integer not null
    constraint fkl92c4o1k283np8rvxf4hwxx0o
    references public.users,
    book_id integer not null
    constraint fkan7lio80mkgx5jilttuy573qj
    references public.books,
    primary key (user_id, book_id)
    );

alter table public.user_favorite_books
    owner to "bookstoreApplication";