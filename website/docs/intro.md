---
sidebar_position: 1
title: Overview
slug: /intro
---

# Sensorimotor Stickies

**A modular, body-mounted wearable platform for real-time motion sensing and localized feedback.**

Sensorimotor Stickies is an open-source wearable platform designed to support rapid prototyping of closed-loop, on-body sensing and feedback applications. The system uses small wireless modules — "Stickies" — that can be placed on different body regions to sense motion, communicate over Bluetooth Low Energy, and deliver localized feedback such as vibration cues.

This project is intended for researchers, students, and developers interested in wearable interaction, movement training, rehabilitation, motor learning, human-computer interaction, and body-centered feedback systems.

<div style={{position: 'relative', paddingBottom: '56.25%', height: 0, overflow: 'hidden', borderRadius: 'var(--ifm-global-radius)'}}>
  <iframe
    src="https://www.youtube.com/embed/Ifbx_Xm2LrE"
    title="Sensorimotor Stickies demo video"
    style={{position: 'absolute', top: 0, left: 0, width: '100%', height: '100%', border: 0}}
    allow="accelerometer; autoplay; clipboard-write; encrypted-media; gyroscope; picture-in-picture; web-share"
    allowFullScreen
  ></iframe>
</div>

## How It Works

Sensorimotor Stickies treats closed-loop, on-body sensing and feedback as a **reconfigurable platform** rather than a one-off build. The same hardware, firmware, and app can be reconfigured across tasks, users, and training goals without rewriting code.

![Implementation architecture: sensing & feedback stickies and the companion app sit on top of a hardware, firmware/BLE, configuration model, and runtime stack](/img/figures/architecture-layers.png)

### Three layers

**Wearable layer.** Two kinds of small, adhesive BLE modules — **sensing stickies** and **feedback stickies** — can be placed anywhere on the body as needed. A sensing sticky integrates a 6-axis IMU and an expansion port for optional add-on sensing, including a thin tactile-sensing patch. A feedback sticky integrates a motor driver and a vibrotactile motor. Each sticky is roughly 2.5 × 2.5 × 0.8 cm and weighs about 2.5 g including its detachable rechargeable LiPo battery, packaged in a breathable, water-resistant pouch and adhered with skin-safe tape (medical, kinesiology, or waterproof silicone).

**Embedded layer.** Two reusable, role-specific firmware images — one shared across all sensing stickies, one shared across all feedback stickies — run on the same low-power BLE platform. Sensing firmware streams raw IMU data (and tactile data, when a tactile extension is attached) over BLE; feedback firmware receives motor commands and renders vibration patterns on-device. Because the firmware is generic, adding a new task never requires a firmware rewrite.

<img
  src={require('@site/static/img/figures/configuration-model.png').default}
  alt="The body-centered configuration model: sensing derives states, feedback policies map states to actions via conditions, and the Task / Feedback Policy / Session Config objects compose the on-body workflow from select through calibrate to run"
  style={{float: 'right', width: '40%', marginLeft: '1.5rem', marginBottom: '1rem', borderRadius: 'var(--ifm-global-radius)'}}
/>

**Configuration model.** A body-centered configuration model lets users specify sensing and feedback in anatomical and task-level terms rather than raw device IDs:

- A **task** specifies which sensing stickies are needed, where they're placed on the body, what calibration motion the user performs, and which body-state metrics get computed (joint angle, segment orientation/motion, or tactile contact/pressure).
- A **feedback policy** defines named states as conditions over those metrics, and the actions (vibration patterns on one or more feedback stickies) that should trigger when conditions are met. A task can have multiple feedback policies.
- A **session configuration** instantiates a task with a chosen policy for a particular session — selecting feedback locations, tuning thresholds/parameters, and adjusting vibration settings — without redefining the task or authoring a new policy from scratch.

<div style={{clear: 'both'}} />

### The companion app

The Android companion app is the user-facing realization of this model: it walks users through selecting or authoring a task, placing and assigning stickies, running calibration, choosing or authoring a feedback policy, tuning session settings, and running the training session. See **[Using the App](/docs/use/app-usage)** for the step-by-step workflow.

### Why this matters

Most closed-loop sensorimotor training systems are built as task-specific one-offs, even though the underlying sensing-and-feedback stack is largely the same across applications (rehabilitation, sports technique training, ergonomics, procedural skill training like CPR compression). Sensorimotor Stickies keeps the hardware and firmware constant and pushes what changes — sensing metrics, placements, calibration, and feedback logic — up into a reusable configuration layer, so the same stickies can be patched onto the body and reconfigured for a new task in minutes.

## Applications

The same hardware and firmware have been reconfigured across a wide range of training scenarios — from collegiate athletic training to physical therapy to procedural skill training — without task-specific rewrites.

## Where to go next

- **[Use Stickies](/docs/use/firmware-setup)** — you have physical Stickies: flash firmware, attach them to the body, connect to the companion app, and run a session.
- **[Get Stickies](/docs/build/pcb-electronics)** — get physical Stickies: PCB design and bill of materials.
- **[Develop Stickies](/docs/develop/ble-api)** — build your own software against the exposed BLE API.
- **[Troubleshooting](/docs/troubleshooting)** — common issues and fixes.
