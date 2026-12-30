-- Small independent dataset, never reads or updates sys_region.
create table demo_crud_region (
    code text primary key, parent_code text not null, name text not null
);
create index demo_crud_region_parent on demo_crud_region(parent_code);
insert into demo_crud_region(code, parent_code, name) values
    ('33', '00', '浙江省'), ('32', '00', '江苏省'),
    ('3301', '33', '杭州市'), ('3302', '33', '宁波市'),
    ('3201', '32', '南京市'), ('3205', '32', '苏州市'),
    ('330106', '3301', '西湖区'), ('330108', '3301', '滨江区'),
    ('330203', '3302', '海曙区'), ('330212', '3302', '鄞州区'),
    ('320106', '3201', '鼓楼区'), ('320102', '3201', '玄武区'),
    ('320508', '3205', '姑苏区'), ('320506', '3205', '吴中区');

create table demo_crud_address (
    id integer primary key autoincrement, name text not null,
    province_code text not null, city_code text not null, district_code text not null,
    street text not null
);
insert into demo_crud_address(name, province_code, city_code, district_code, street) values
    ('许宁', '32', '3205', '320508', '平江路 6 号'),
    ('唐雨', '33', '3302', '330203', '中山西路 17 号'),
    ('林青', '32', '3201', '320106', '中央路 12 号'),
    ('陈明远', '33', '3301', '330108', '江南大道 28 号'),
    ('周予安', '32', '3201', '320102', '珠江路 20 号'),
    ('林子涵', '33', '3301', '330106', '文三路 8 号');
