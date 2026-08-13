/**
 * Sticky placement configs for the homepage illustration, one per
 * scenario from the paper's Table 5 ("Example tasks expressed via our
 * model"). Marker coordinates are the same normalized (0-1) body-segment
 * positions defined in the companion app's `BodySegments` object
 * (ui/components/BodySilhouette.kt) — not invented, aside from the
 * front/back waist markers for Balance Training, which are stylized
 * (this is a single front-view diagram, so "front" and "back" placements
 * are approximated as offsets above/below the trunk sensing marker).
 */

export type StickyMarker = {
  x: number;
  y: number;
  type: 'sensing' | 'feedback';
  label: string;
};

export type StickyConfig = {
  title: string;
  markers: StickyMarker[];
};

export const STICKY_CONFIGS: StickyConfig[] = [
  {
    title: 'Balance Training',
    markers: [
      {x: 0.5, y: 0.42, type: 'sensing', label: 'Trunk orientation'},
      {x: 0.5, y: 0.395, type: 'feedback', label: 'Front waist'},
      {x: 0.32, y: 0.42, type: 'feedback', label: 'Left waist'},
      {x: 0.5, y: 0.445, type: 'feedback', label: 'Back waist'},
      {x: 0.68, y: 0.42, type: 'feedback', label: 'Right waist'},
    ],
  },
  {
    title: 'Arm-Elevation Ergonomics',
    markers: [
      {
        x: 0.23,
        y: 0.27,
        type: 'sensing',
        label: 'Left upper arm orientation',
      },
      {
        x: 0.77,
        y: 0.27,
        type: 'sensing',
        label: 'Right upper arm orientation',
      },
      {x: 0.77, y: 0.32, type: 'feedback', label: 'Dominant upper arm'},
    ],
  },
  {
    title: 'Knee Angling for Snowboarding',
    markers: [
      {x: 0.41, y: 0.84, type: 'sensing', label: 'Left knee flexion'},
      {x: 0.38, y: 0.6, type: 'sensing', label: 'Left thigh orientation'},
      {x: 0.39, y: 0.73, type: 'feedback', label: 'Left knee'},
      {x: 0.36, y: 0.47, type: 'feedback', label: 'Left hip'},
    ],
  },
  {
    title: 'CPR Compression Training',
    markers: [
      {x: 0.23, y: 0.27, type: 'sensing', label: 'Left elbow angle'},
      {x: 0.17, y: 0.42, type: 'sensing', label: 'Left backhand tactile'},
      {x: 0.2, y: 0.35, type: 'feedback', label: 'Left elbow'},
      {x: 0.89, y: 0.51, type: 'feedback', label: 'Right hand'},
    ],
  },
];
