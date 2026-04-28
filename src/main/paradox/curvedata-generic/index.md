## Curvedata Generic

CurveData generic is a data structure that attempts to standardize machine connectivity data into a common format,
enabling simpler usage for users and applications.
It was initially developed as part of the [CLDA project](https://inside-docupedia.bosch.com/confluence/x/tpL86w) and its data pipelines.

Example Message:

```json
{
  "message_name": "",
  "version": "",
  "unique_id": "",
  "global_machine_identifier": "",
  "not_parseable": "false",
  "event_category": "PartProcess",
  "uniquepart_id": "01221009003991072506043330A20179",
  "location_id": "00000000020602450001100310001",
  "line_number": "0206",
  "station_number": "",
  "process_number": "624",
  "process_prefix": "uva",
  "result_timestamp": "2025-06-07T12:14:00.000Z",
  "reference_key": "206.245.1.1.31.1_20250607141319",
  "event_metadata": [
    {
      "key": "",
      "value": ""
    }
  ],
  "event_result_value": [
    {
      "name": "",
      "value": "",
      "result": "9",
      "lolim": "0",
      "uplim": "0",
      "setvalue": "0",
      "checktype": "3",
      "unit": "",
      "datatype": "4"
    }
  ],
  "curvedata": [
    {
      "subset_name": "mover_position",
      "type": "uv_tunnel",
      "x_unit": "msec",
      "y1_unit": "mm",
      "y2_unit": "mm",
      "y3_unit": "mm",
      "x_name": "uvameastime",
      "y1_name": "uvaxaxispos",
      "y2_name": "uvayaxispos",
      "y3_name": "uvazaxispos",
      "curve": [
        {
          "x": 0.0,
          "y1": 6180.0293,
          "y2": 58.9999,
          "y3": 19.4999
        },
        {
          "x": 10.0,
          "y1": 6180.015,
          "y2": 58.9999,
          "y3": 19.4999
        },
        {
          "x": 20.0,
          "y1": 6180.0093,
          "y2": 58.9999,
          "y3": 19.4999
        }
      ],
      "curve_metadata": [
        {
          "key": "adtmeasvalues",
          "value": "302"
        }
      ]
    }
  ]
}
```

The `curvedata-generic` module in this repository implements a pipeline that transfers machine connectivity data in this format to the Manufacturing Analytics Platform (MAP).
It uses the [vasapi library](https://github.boschdevcloud.com/bios-asc/vasapi) to consume `curvedata-generic` messages published to kafka and transport them to MAP (Databricks on Azure).

## Derived Data Products

| Data Product Name     | View Name(s)                                                                                         |
|----------------------|------------------------------------------------------------------------------------------------------|
| ServoPress Promess | servopress_promess_cycle,servopress_promess_variables, servopress_promess_curves                     |
| QDAS             | qdas_pull_bww,qdas_pull_lsb,qdas_shear_bww, qdas_shear_lsb, qdas_wli_bww, qdas_wli_ldf,qdas_wli_lsb,qdas_wli_ssa |

@@@ index
* [Data Products](data-products/index.md)
@@@