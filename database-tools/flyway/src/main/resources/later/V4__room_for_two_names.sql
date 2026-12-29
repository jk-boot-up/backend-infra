-- Only adds. The program that is still running knows nothing about these columns, and keeps working.
alter table member add column first_name varchar(50);
alter table member add column last_name varchar(50);
update member set first_name = substring(name, 1, locate(' ', name) - 1),
                  last_name = substring(name, locate(' ', name) + 1);
