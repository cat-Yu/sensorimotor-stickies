import {themes as prismThemes} from 'prism-react-renderer';
import type {Config} from '@docusaurus/types';
import type * as Preset from '@docusaurus/preset-classic';

// This runs in Node.js - Don't use client-side code here (browser APIs, JSX...)

const config: Config = {
  title: 'Sensorimotor Stickies',
  tagline:
    'An Open Reconfigurable On-Body Platform for Closed-Loop Sensorimotor Training',
  favicon: 'img/favicon-source.png',

  // Future flags, see https://docusaurus.io/docs/api/docusaurus-config#future
  future: {
    v4: true, // Improve compatibility with the upcoming Docusaurus v4
  },

  // Set the production url of your site here
  url: 'https://cat-yu.github.io',
  // Set the /<baseUrl>/ pathname under which your site is served
  // For GitHub pages deployment, it is often '/<projectName>/'
  baseUrl: '/sensorimotor-stickies/',

  // GitHub pages deployment config.
  organizationName: 'cat-Yu', // GitHub org/user name.
  projectName: 'sensorimotor-stickies', // GitHub repo name.
  deploymentBranch: 'gh-pages',

  onBrokenLinks: 'throw',

  // This site must not be indexed or turn up in search results while the
  // paper is under anonymous review. Adds a noindex/nofollow meta tag to
  // every page and skips sitemap.xml generation.
  noIndex: true,

  i18n: {
    defaultLocale: 'en',
    locales: ['en'],
  },

  presets: [
    [
      'classic',
      {
        docs: {
          sidebarPath: './sidebars.ts',
          editUrl: undefined,
        },
        blog: false,
        theme: {
          customCss: './src/css/custom.css',
        },
      } satisfies Preset.Options,
    ],
  ],

  themeConfig: {
    image: 'img/thumbnail.png',
    colorMode: {
      defaultMode: 'light',
      disableSwitch: true,
      respectPrefersColorScheme: false,
    },
    navbar: {
      title: 'Sensorimotor Stickies',
      logo: {
        src: 'img/thumbnail-logo.png',
        alt: 'Sensorimotor Stickies',
      },
      items: [
        {
          type: 'docSidebar',
          sidebarId: 'docsSidebar',
          position: 'left',
          label: 'Docs',
        },
        {
          href: 'https://youtu.be/52ZLJSC1YV0',
          label: 'Video',
          position: 'right',
        },
        {
          href: 'https://github.com/cat-Yu/sensorimotor-stickies',
          label: 'GitHub',
          position: 'right',
        },
      ],
    },
    prism: {
      theme: prismThemes.github,
      darkTheme: prismThemes.dracula,
    },
  } satisfies Preset.ThemeConfig,
};

export default config;
