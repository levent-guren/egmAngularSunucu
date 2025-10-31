CREATE TABLE misafir (
  id varchar2(36) primary key,
  adi varchar2(100) not null,
  giris_tarihi timestamp,
  cikis_tarihi timestamp,
  otel_id varchar2(36),
  constraint misafir_otel_fk foreign key(otel_id) references otel(id));
