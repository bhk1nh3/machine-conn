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

| Data Product Name     | View Name(s)                                                                                                     |
|-----------------------|------------------------------------------------------------------------------------------------------------------|
| ServoPress Promess    | servopress_promess_cycle,servopress_promess_variables, servopress_promess_curves                                 |
| QDAS                  | qdas_pull_bww,qdas_pull_lsb,qdas_shear_bww, qdas_shear_lsb, qdas_wli_bww, qdas_wli_ldf,qdas_wli_lsb,qdas_wli_ssa |

## Assumption and Convention

* The pipeline reads kafka topic from a different pattern such as `kfkhwshared00.kfkhwshared00.<plant>.stream.machine-conn-generic.json.processed` other than standard pattern `kfkhwshared00.<plant>.<plant>.stream.machine-conn-generic.json.processed`. This is because certain plants which doesn't have dedicated FLOW setup, are deployed in central-p FLOW instance.
* The view creation statement of Q-DAS is included in this pipeline, to avoid adding additional folder and use of separate compute. In future these views can be removed once the plant users are familiar to use consolidated view `qdas_spc`.
* Q-DAS views statement are specific to RTP2 only.
* For promess, Gaugings data is not mapped in flow connectors ( this as per requirement , aligned with ANP Plant PDO)

@@@ index
* [Data Products](data-products/index.md)
@@@