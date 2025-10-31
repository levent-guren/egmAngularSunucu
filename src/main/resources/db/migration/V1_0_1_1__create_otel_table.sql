CREATE TABLE otel (
  id varchar2(36) primary key,
  adi varchar2(100) not null,
  personel_id varchar2(36),
  constraint otel_personel_fk foreign key(personel_id) references personel(id));
