-- Loaded only with the "dev" profile. Password of every user: password123
insert into users (full_name, email, password_hash, phone, role, status)
values ('Dev Admin', 'admin@gym.local', '$2a$10$zK6PYmcX4Lvn8/RUizng6eEK1JpMZv9toaHepDhDV/SPblyNcpPd6', '01000000001', 'ADMIN', 'ACTIVE'),
       ('Dev Coach', 'coach@gym.local', '$2a$10$zK6PYmcX4Lvn8/RUizng6eEK1JpMZv9toaHepDhDV/SPblyNcpPd6', '01000000002', 'COACH', 'ACTIVE'),
       ('Dev Client', 'client@gym.local', '$2a$10$zK6PYmcX4Lvn8/RUizng6eEK1JpMZv9toaHepDhDV/SPblyNcpPd6', '01000000003', 'CLIENT', 'ACTIVE')
on conflict do nothing;

insert into administrators (id) select id from users where email = 'admin@gym.local' on conflict do nothing;
insert into coaches (id, bio) select id, 'Strength coach' from users where email = 'coach@gym.local' on conflict do nothing;
insert into coach_specializations (coach_id, specialization)
select id, 'STRENGTH' from users where email = 'coach@gym.local' on conflict do nothing;
insert into clients (id, date_of_birth, fitness_goals)
select id, date '2000-01-01', 'Build strength' from users where email = 'client@gym.local' on conflict do nothing;

insert into gyms (name, location, contact_phone, contact_email, status)
select 'Dev Gym', 'Cairo', '01000000000', 'dev@gym.local', 'ACTIVE'
where not exists (select 1 from gyms where contact_email = 'dev@gym.local');

insert into gym_administrators (gym_id, administrator_id)
select g.id, u.id from gyms g, users u
where g.contact_email = 'dev@gym.local' and u.email = 'admin@gym.local' on conflict do nothing;
insert into gym_coaches (gym_id, coach_id)
select g.id, u.id from gyms g, users u
where g.contact_email = 'dev@gym.local' and u.email = 'coach@gym.local' on conflict do nothing;

insert into operating_hours (gym_id, day_of_week, open_time, close_time)
select g.id, d, time '08:00', time '22:00'
from gyms g,
     unnest(array ['MONDAY', 'TUESDAY', 'WEDNESDAY', 'THURSDAY', 'FRIDAY', 'SATURDAY', 'SUNDAY']) d
where g.contact_email = 'dev@gym.local' on conflict do nothing;

insert into subscription_plans (gym_id, name, duration_days, price, active)
select g.id, 'Monthly', 30, 500.00, true from gyms g
where g.contact_email = 'dev@gym.local'
  and not exists (select 1 from subscription_plans p where p.gym_id = g.id and p.name = 'Monthly');

insert into memberships (client_id, gym_id, joined_at, status)
select u.id, g.id, current_date, 'ACTIVE' from gyms g, users u
where g.contact_email = 'dev@gym.local' and u.email = 'client@gym.local'
  and not exists (select 1 from memberships m where m.client_id = u.id and m.gym_id = g.id);

insert into subscriptions (membership_id, plan_id, start_date, end_date, status)
select m.id, p.id, current_date, current_date + p.duration_days - 1, 'ACTIVE'
from memberships m
         join users u on u.id = m.client_id and u.email = 'client@gym.local'
         join gyms g on g.id = m.gym_id and g.contact_email = 'dev@gym.local'
         join subscription_plans p on p.gym_id = g.id and p.name = 'Monthly'
where not exists (select 1 from subscriptions s where s.membership_id = m.id);
