## CLDA

Cluster 2 includes the latest generation of final assembly lines which are highly flexible and therefore also complex
In order to support ramp-up and optimize production, applications based on standardized data are to be applied in cluster 2

Example Message:

```json
{
  "Version": "1.0",
  "TimeStamp": "2026-04-20T17:45:39.642+02:00",
  "UniqueID": "87c80f3f-02d8-4d97-ba0b-b54f476e8486",
  "MessageName": "messageNameXY",
  "MessageBody": {
    "values": {
      "values": {
        "1": {
          "name": "twaEmissionOnTime",
          "value": "1225",
          "result": "9",
          "lolim": "0",
          "uplim": "0",
          "setvalue": "0",
          "checktype": "3",
          "unit": "ms",
          "datatype": "3"
        },
        "2": {
          "name": "twaEmissionOffTime",
          "value": "4525",
          "result": "9",
          "lolim": "0",
          "uplim": "0",
          "setvalue": "0",
          "checktype": "3",
          "unit": "ms",
          "datatype": "3"
        },
        "3": {
          "name": "twaShutterOpenTime",
          "value": "235.0",
          "result": "9",
          "lolim": "0",
          "uplim": "0",
          "setvalue": "0",
          "checktype": "3",
          "unit": "ms",
          "datatype": "4"
        },
        "4": {
          "name": "twaShutterCloseTime",
          "value": "215.0",
          "result": "9",
          "lolim": "0",
          "uplim": "0",
          "setvalue": "0",
          "checktype": "3",
          "unit": "ms",
          "datatype": "4"
        },
        "5": {
          "name": "twaSpeedPosBackwards",
          "value": "285.0",
          "result": "9",
          "lolim": "0",
          "uplim": "0",
          "setvalue": "0",
          "checktype": "3",
          "unit": "mm/s",
          "datatype": "4"
        },
        "6": {
          "name": "twaSpeedPosUpwards",
          "value": "285.0",
          "result": "9",
          "lolim": "0",
          "uplim": "0",
          "setvalue": "0",
          "checktype": "3",
          "unit": "mm/s",
          "datatype": "4"
        },
        "7": {
          "name": "",
          "value": "",
          "result": "0",
          "lolim": "",
          "uplim": "",
          "setvalue": "",
          "checktype": "0",
          "unit": "",
          "datatype": "0"
        },
        "8": {
          "name": "",
          "value": "",
          "result": "0",
          "lolim": "",
          "uplim": "",
          "setvalue": "",
          "checktype": "0",
          "unit": "",
          "datatype": "0"
        },
        "9": {
          "name": "",
          "value": "",
          "result": "0",
          "lolim": "",
          "uplim": "",
          "setvalue": "",
          "checktype": "0",
          "unit": "",
          "datatype": "0"
        },
        "10": {
          "name": "",
          "value": "",
          "result": "0",
          "lolim": "",
          "uplim": "",
          "setvalue": "",
          "checktype": "0",
          "unit": "",
          "datatype": "0"
        },
        "11": {
          "name": "",
          "value": "",
          "result": "0",
          "lolim": "",
          "uplim": "",
          "setvalue": "",
          "checktype": "0",
          "unit": "",
          "datatype": "0"
        },
        "12": {
          "name": "",
          "value": "",
          "result": "0",
          "lolim": "",
          "uplim": "",
          "setvalue": "",
          "checktype": "0",
          "unit": "",
          "datatype": "0"
        }
      }
    },
    "tool": {
      "toolarray": {
        "1": {
          "toolid": "",
          "state": "0",
          "counter": "0",
          "family": ""
        },
        "2": {
          "toolid": "",
          "state": "0",
          "counter": "0",
          "family": ""
        }
      }
    },
    "material": {
      "materialarray": {
        "1": {
          "matid": "",
          "qty": "0",
          "identifier": "",
          "typeno": "",
          "typevar": "",
          "class": "",
          "batch": "",
          "vendor": "",
          "handlingmode": "0"
        },
        "2": {
          "matid": "",
          "qty": "0",
          "identifier": "",
          "typeno": "",
          "typevar": "",
          "class": "",
          "batch": "",
          "vendor": "",
          "handlingmode": "0"
        }
      }
    },
    "meslocation": {
      "meslocationid": "0850PBS0020603700001100110001",
      "mesplantid": "0850",
      "mesproductid": "PBS",
      "mesareaid": "0",
      "globalmachineidentifier": "LDS Stat370",
      "meslineno": "0206",
      "messtationno": "0370",
      "messtationidx": "0001",
      "mesfunctionno": "1",
      "mesworkpos": "0011",
      "mestoolpos": "0001",
      "mesprocessno": "266"
    },
    "partidentification": {
      "uniquepartid": "01912011815861292604193330A20179",
      "productpartno": "0265957271",
      "productpartvariant": "0000",
      "referencekey": "206.370.1.1.11.1_20260420174539"
    }
  }
}
```

## Pipeline Implementation

The `clda` module in this repository implements the pipeline for CLDA data. The pipeline supports data validation, transformation, and enrichment.

## References

- [CLDA Project Documentation](https://inside-docupedia.bosch.com/confluence/x/tpL86w)

@@@ index
* [Data Products](data-products/index.md)
@@@