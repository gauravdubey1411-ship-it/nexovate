begin;
create table public.support_tickets(id uuid primary key default gen_random_uuid(),customer_id uuid not null references auth.users(id),subject text not null check(char_length(subject) between 1 and 160),body text not null check(char_length(body) between 1 and 5000),status text not null default 'open' check(status in ('open','in_progress','resolved')),reply text,created_at timestamptz not null default now());
alter table public.support_tickets enable row level security;
create policy ticket_read on public.support_tickets for select to authenticated using(customer_id=auth.uid() or public.is_owner());
create policy ticket_submit on public.support_tickets for insert to authenticated with check(customer_id=auth.uid() and status='open' and reply is null);
create policy ticket_owner on public.support_tickets for all to authenticated using(public.is_owner()) with check(public.is_owner());
create index on public.support_tickets(customer_id);
commit;