# Offline U.S. ZIP location data

Akbar Academy packages representative latitude and longitude points from the U.S. Census Bureau's [2025 ZIP Code Tabulation Areas Gazetteer](https://www.census.gov/geographies/reference-files/time-series/geo/gazetteer-files.2025.html). The binary index has 33,791 rows. It is a geographic approximation, not a USPS address or ZIP verification service. Some ZIPs, including codes without a corresponding Census area, may not match. It covers the 50 states, D.C., and Puerto Rico. A ZIP choice never changes the time zone automatically; the settings card shows the effective time zone.

To regenerate from the [official source archive](https://www2.census.gov/geo/docs/maps-data/data/gazetteer/2025_Gazetteer/2025_Gaz_zcta_national.zip):

```sh
python3 scripts/import-zcta.py 2025_Gaz_zcta_national.zip app/src/main/assets/location/us-zcta-2025.zcta
```

The importer checks the archive checksum and validates the source rows. The asset uses a `.zcta` extension to preserve the gzip payload in Android packaging. Output is gzip with a zero timestamp, a big-endian row count, and sorted triples of ZIP as an integer, latitude in microdegrees, and longitude in microdegrees. In the UI, ZIP values remain five digits, including leading zeroes.
