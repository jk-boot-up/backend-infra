#!/bin/bash
# A tiny Ceph cluster in one container, for learning only: one monitor, three storage servers in memory, one S3 gateway.
set -e
mkdir -p /etc/ceph /ceph/mon /ceph/run
cat > /etc/ceph/ceph.conf <<'CONF'
[global]
fsid = 6f1a4b9e-0000-4000-8000-5eed5eed5eed
mon host = 127.0.0.1
# No passwords inside this one container. Never do this on a real network.
auth cluster required = none
auth service required = none
auth client required = none
osd pool default size = 3
osd pool default min size = 2
osd pool default pg num = 8
osd pool default pg autoscale mode = off
osd crush chooseleaf type = 0
osd objectstore = memstore
memstore device bytes = 268435456
osd memory target = 939524096
mon allow pool size one = false
osd heartbeat interval = 1
osd heartbeat grace = 4
mon osd min down reporters = 1
mon osd down out interval = 0
run dir = /ceph/run
log to file = false
[mon.a]
mon data = /ceph/mon
[client.rgw]
rgw frontends = beast endpoint=0.0.0.0:8000
rgw thread pool size = 16
CONF
monmaptool --create --add a 127.0.0.1 --fsid 6f1a4b9e-0000-4000-8000-5eed5eed5eed /ceph/monmap
ceph-mon --mkfs -i a --monmap /ceph/monmap
ceph-mon -i a
for i in 0 1 2; do
  mkdir -p /ceph/osd$i
  id=$(ceph osd create)
  ceph osd crush add osd.$id 1.0 host=room$id root=default
  ceph-osd -i $id --osd-data /ceph/osd$i --mkfs
  ceph-osd -i $id --osd-data /ceph/osd$i
done
ceph osd pool create seeds 8
ceph osd pool application enable seeds story
radosgw-admin user create --uid=gardener --display-name=Gardener --access-key="$S3_NAME" --secret-key="$S3_PASSWORD" > /dev/null
radosgw -n client.rgw
echo "THE SEED VAULT IS OPEN"
exec sleep infinity
