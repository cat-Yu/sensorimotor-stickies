# Sensorimotor Stickies

---

**An Open Reconfigurable On-Body Platform for Closed-Loop Sensorimotor Training**

[![License](https://img.shields.io/badge/License-Non--commercial-b0a740)](LICENSE)
[![Website](https://img.shields.io/badge/Website-stickies.catherineyu.com-2b6cb0)](https://stickies.catherineyu.com/)

## Repository structure

```
.
├── PCB/                  Schematics and PCB layouts (EasyEDA .epro2 + PDF)
│   ├── Sensing_Sticky/       Sensing Sticky board
│   ├── Feedback_Sticky/      Feedback Sticky board
│   └── Sensing_Expansions/   Breakout and tactile-patch expansion boards
├── firmware/              Prebuilt firmware images (.hex) for sensing and feedback Stickies
├── app/                   Companion Android apps
│   ├── SensorimotorStickies/ End-user app (prebuilt APK)
│   └── StickyDebugger/       BLE debugging/characterization tool (Android Studio project)
├── website/               Docusaurus documentation site (stickies.catherineyu.com)
│   └── docs/
│       ├── get/               Ordering PCBs/PCBAs and electronics
│       ├── use/                Firmware setup, attaching to body, app usage
│       └── develop/            BLE API and reference implementations
└── LICENSE
```

## Documentation

Full setup, usage, and development docs are at **[stickies.catherineyu.com](https://stickies.catherineyu.com/)**.
