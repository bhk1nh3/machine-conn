## Curvedata OPP

CurveData OPP is a data structure that attempts to standardize machine connectivity data into a standard format named [Open Production Protocol](https://github.boschdevcloud.com/NexeedFoundation/OpenProductionProtocol/tree/master/src/v1.0/content/product-quality/process-result)

Example Message:

```json
{
  "header": {
    "type": "request",
    "version": "2.0",
    "source": {
      "id": "tfmM921",
      "type": "",
      "context": {
        "sapPlantId": "369W",
        "product": "ppe",
        "processPrefix": "tfm",
        "processNumber": "820",
        "lineNo": "604",
        "statNo": "0690",
        "statIdx": "0001",
        "area": "p",
        "messageName": "tfm.processcurve.asmpt.cleaning",
        "fuNo": "1",
        "workPos": "0003",
        "toolPos": "0001"
      }
    }
  },
  "body": {
    "domainRequests": [
      {
        "version": "2.0",
        "content": {
          "processEndTimestamp": "2025-02-27T06:39:51Z",
          "referenceId": "f31f9064-cb8b-4988-8dbe-b92820d64f9f",
          "program": {
            "name": "PM6"
          },
          "measurements": [
            {
              "name": "tfmTmpGraph",
              "timestamp": "2025-02-27T06:39:51Z",
              "series": [
                {
                  "name": "tfmGraphTime",
                  "xAxis": true,
                  "values": [
                    0.1,
                    0.2,
                    0.3,
                    0.4,
                    0.5
                  ]
                },
                {
                  "name": "tfmMoldToolTopTmp01",
                  "xAxis": false,
                  "values": [
                    174.9,
                    174.9,
                    174.9,
                    174.9,
                    174.9
                  ]
                },
                {
                  "name": "tfmMoldToolTopTmp02",
                  "xAxis": false,
                  "values": [
                    174.9,
                    174.9,
                    174.9,
                    174.9,
                    174.9
                  ]
                },
                {
                  "name": "tfmMoldToolTopTmp03",
                  "xAxis": false,
                  "values": [
                    174.9,
                    174.9,
                    174.9,
                    174.9,
                    174.9
                  ]
                },
                {
                  "name": "tfmMoldToolTopTmp04",
                  "xAxis": false,
                  "values": [
                    175.0,
                    175.0,
                    175.0,
                    175.0,
                    175.0
                  ]
                },
                {
                  "name": "tfmMoldToolTopTmp05",
                  "xAxis": false,
                  "values": [
                    175.1,
                    175.1,
                    175.1,
                    175.1,
                    175.1
                  ]
                },
                {
                  "name": "tfmMoldToolTopTmp06",
                  "xAxis": false,
                  "values": [
                    180.0,
                    180.0,
                    180.0,
                    180.0,
                    180.0
                  ]
                },
                {
                  "name": "tfmMoldToolBtmTmp01",
                  "xAxis": false,
                  "values": [
                    174.9,
                    174.9,
                    174.9,
                    174.9,
                    174.9
                  ]
                },
                {
                  "name": "tfmMoldToolBtmTmp02",
                  "xAxis": false,
                  "values": [
                    175.1,
                    175.1,
                    175.1,
                    175.1,
                    175.1
                  ]
                },
                {
                  "name": "tfmMoldToolBtmTmp03",
                  "xAxis": false,
                  "values": [
                    175.0,
                    175.0,
                    175.0,
                    175.0,
                    175.0
                  ]
                },
                {
                  "name": "tfmMoldToolBtmTmp04",
                  "xAxis": false,
                  "values": [
                    174.9,
                    174.9,
                    174.9,
                    174.9,
                    174.9
                  ]
                },
                {
                  "name": "tfmMoldToolBtmTmp05",
                  "xAxis": false,
                  "values": [
                    175.0,
                    175.0,
                    175.0,
                    175.0,
                    175.0
                  ]
                },
                {
                  "name": "tfmMoldToolBtmTmp06",
                  "xAxis": false,
                  "values": [
                    175.3,
                    175.3,
                    175.3,
                    175.3,
                    175.3
                  ]
                }
              ]
            },
            {
              "name": "tfmMoldGraph",
              "timestamp": "2025-02-27T06:39:51Z",
              "series": [
                {
                  "name": "tfmGraphTime",
                  "xAxis": true,
                  "values": [
                    0.1,
                    0.2,
                    0.3,
                    0.4,
                    0.5
                  ]
                },
                {
                  "name": "tfmTransferPos",
                  "xAxis": false,
                  "values": [
                    0.0,
                    0.0,
                    0.0,
                    0.0,
                    0.0
                  ]
                },
                {
                  "name": "tfmTransferPress",
                  "xAxis": false,
                  "values": [
                    0.0,
                    0.0,
                    0.0,
                    0.0,
                    0.0
                  ]
                },
                {
                  "name": "tfmTransferSpd",
                  "xAxis": false,
                  "values": [
                    0.0,
                    0.0,
                    0.0,
                    0.0,
                    0.0
                  ]
                },
                {
                  "name": "tfmClampForce",
                  "xAxis": false,
                  "values": [
                    -2.2,
                    -2.1,
                    -2.1,
                    -2.1,
                    -2.2
                  ]
                },
                {
                  "name": "tfmClampPos",
                  "xAxis": false,
                  "values": [
                    7.9,
                    7.9,
                    7.9,
                    7.9,
                    7.9
                  ]
                },
                {
                  "name": "tfmTransferVac",
                  "xAxis": false,
                  "values": [
                    1017.2,
                    1017.2,
                    1015.8,
                    1013.0,
                    1014.4
                  ]
                }
              ]
            },
            {
              "name": "tfmRPinGraph",
              "timestamp": "2025-02-27T06:39:51Z",
              "series": [
                {
                  "name": "tfmGraphTime",
                  "xAxis": true,
                  "values": [
                    0.1,
                    0.2,
                    0.3,
                    0.4,
                    0.5
                  ]
                },
                {
                  "name": "tfmRPinUpMotorCurrent",
                  "xAxis": false,
                  "values": [
                    0.1,
                    0.0,
                    0.6,
                    1.2,
                    0.9
                  ]
                },
                {
                  "name": "tfmRPinUpMotorPosition",
                  "xAxis": false,
                  "values": [
                    0.0,
                    0.0,
                    0.0,
                    0.0,
                    0.0
                  ]
                }
              ]
            }
          ],
          "processValues": [
            {
              "name": "tfmMoldToolSetTmp",
              "value": 175.0
            },
            {
              "name": "tfmMoldToolTopTmpOff01",
              "value": 31.0
            },
            {
              "name": "tfmMoldToolTopTmpOff02",
              "value": 31.0
            },
            {
              "name": "tfmMoldToolTopTmpOff03",
              "value": 31.0
            },
            {
              "name": "tfmMoldToolTopTmpOff04",
              "value": 31.0
            },
            {
              "name": "tfmMoldToolTopTmpOff05",
              "value": 29.0
            },
            {
              "name": "tfmMoldToolTopTmpOff06",
              "value": 29.0
            },
            {
              "name": "tfmMoldToolBtmTmpOff01",
              "value": 31.0
            },
            {
              "name": "tfmMoldToolBtmTmpOff02",
              "value": 31.0
            },
            {
              "name": "tfmMoldToolBtmTmpOff03",
              "value": 31.0
            },
            {
              "name": "tfmMoldToolBtmTmpOff04",
              "value": 31.0
            },
            {
              "name": "tfmMoldToolBtmTmpOff05",
              "value": 31.0
            },
            {
              "name": "tfmMoldToolBtmTmpOff06",
              "value": 31.0
            },
            {
              "name": "tfmTransferSetPress",
              "value": 60.0
            },
            {
              "name": "tfmClampSetForce",
              "value": 80.0
            },
            {
              "name": "tfmPelletPreheatSetTime",
              "value": 3.0
            },
            {
              "name": "tfmClampEjectionSpd",
              "value": 0.8
            },
            {
              "name": "tfmTransferEjectionSpd",
              "value": 2.5
            },
            {
              "name": "tfmRPinEjectionSpd",
              "value": 10.0
            }
          ],
          "customExtension": {
            "tfmCleaningShotType": "Wax",
            "tfmMoldToolTopID": "PMTOP",
            "tfmMoldToolBtmID": "PMBTM",
            "mesLocationId": "01200040000110001000100030001"
          }
        }
      }
    ]
  }
}
```

The `curvedata-opp` module in this repository implements a pipeline that transfers machine connectivity data in this format to the Manufacturing Analytics Platform (MAP).
It uses the [vasapi library](https://github.boschdevcloud.com/bios-asc/vasapi) to consume `curvedata-opp` messages published to kafka and transport them to MAP (Databricks on Azure).

## Derived Data Products

| Data Product Name                                                     | View Name(s)                                                                                                                                          |
|-----------------------------------------------------------------------|-------------------------------------------------------------------------------------------------------------------------------------------------------|
| @ref:[Radar MRR XML](data-products/radar.md)                          | ccs_xml, mrr_xml_raw_vasapi                                                                                                                           |
| @ref:[Atlas Copco Tightening](data-products/atlas_copco.md)           | scr_atlas_copco_tightening                                                                                                                            |
| @ref:[Hybrid Optical Bonding](data-products/hybridoptical-bonding.md) | hob_locationresults_mitsplc,hob_locationresults_loader,hob_locationresults_unloader                                                                   |
| @ref:[Zwick Measurement Tool](data-products/zwick_measurements.md)    | tfm_zwickmeasurement                                                                                                                                  |
| @ref:[Automold Transfermolding](data-products/tfm_automolding.md)     | tfm_asmpt_aoi,tfm_asmpt_cleaning,tfm_asmpt_degating,tfm_asmpt_error,tfm_asmpt_media,tfm_asmpt_molding,tfm_asmpt_parameterchange,tfm_asmpt_performance |
| @ref:[Viscom AOI Haran XML](data-products/viscom_aoi_haran_xml.md)    | oi_viscom_xml_events                                                                                                                                  |
| @ref:[BWW KNS Bonder](data-products/bww_kns_bonder.md)                | bww_kns_bonder                                                                                                                                        |

## Assumption and Convention

* The `uniquepart_id` column in **opp_base** table is populated only when `item.identifier.type` is mapped in OPP converter as **uniquePartId**, otherwise this field will contain null.
* The `series_value_count` column in **opp_measurement_series** is generated by pipeline.
* The `process_value_double` and `process_value_string` available in **opp_process_values** table is for the mapping `values` field from prcoess_value array of OPP.
* The `process_value_string` is always null as process_value array holds only double values.

## Future Improvements

* data type vs unit → shouldn't we rather introduce data type fields and keep unit null if not available? Now, we're mixing unit and data type in the same col

@@@ index
* [Data Products](data-products/index.md)
@@@
