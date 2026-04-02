# Build Process Documentation

## Overview
This document describes the build process and configuration for the rbWeb project. The project has been migrated from Vue CLI to Vite, and this document outlines the merged configuration and build process.

## Configuration Migration

### Original Configuration (vue.config.js)
The project previously used `vue.config.js` with Vue CLI. This file has been backed up as `vue.config.js.bak` and its configuration has been migrated to `vite.config.js`.

### Current Configuration (vite.config.js)
The current build configuration is managed through `vite.config.js`, which includes the following key settings:

#### 1. Plugins
- Vue plugin for Vite
- Compression plugin for production builds (gzip compression)

#### 2. Path Aliases
- `@`: Resolves to `src/`
- `@api`: Resolves to `src/api/`
- `@assets`: Resolves to `src/assets/`
- `@comp`: Resolves to `src/components/`
- `@views`: Resolves to `src/views/`
- `@layout`: Resolves to `src/layout/`
- `@static`: Resolves to `src/static/`
- `@mobile`: Resolves to `src/modules/mobile/`

#### 3. CSS Configuration
- Less preprocessor options with custom Ant Design theme variables
- Global Less file import (`public/color.less`)
- Development source maps enabled

#### 4. Development Server
- Port: 3000
- Auto-open browser on server start
- Proxy configuration for API requests:
  - `/base-boot`: Proxies to `http://localhost:9999`

#### 5. Build Configuration
- Output directory: `dist`
- Source maps: Disabled in production
- Minification: Using Terser with console.log removal in production
- Asset naming: Includes timestamp for cache busting
- Code splitting: Manual chunks for node_modules packages

## Build Process

### Development Mode
To start the development server:

```bash
npm run dev
# or
yarn dev
```

This will start the Vite development server on port 3000 with hot module replacement.

### Production Build
To build the project for production:

```bash
npm run build
# or
yarn build
```

This will create an optimized production build in the `dist` directory, including:
- Minified and compressed assets
- Code splitting for better performance
- Gzip compression for static assets
- Cache-busted filenames with timestamps

### Preview Production Build
To preview the production build locally:

```bash
npm run preview
# or
yarn preview
```

## Key Differences from Vue CLI

1. **Faster Development**: Vite uses ES modules for faster startup and hot module replacement
2. **Simpler Configuration**: Vite's config file is more concise and easier to understand
3. **Build Performance**: Vite's build process is typically faster than Vue CLI
4. **Native ESM Support**: Vite leverages native ES modules in the browser

## Backup
The original `vue.config.js` file has been backed up as `vue.config.js.bak` in case it's needed for reference in the future.

## Troubleshooting

### Build Errors
If you encounter build errors, check the following:
- Ensure all dependencies are installed: `npm install` or `yarn`
- Check for syntax errors in the configuration file
- Verify that the proxy target is correct for your environment

### Development Server Issues
If the development server doesn't start correctly:
- Check if port 3000 is already in use
- Verify the proxy configuration matches your backend setup
- Ensure all required environment variables are set

## Conclusion
The project has been successfully migrated from Vue CLI to Vite, with all necessary configuration merged into `vite.config.js`. This change provides better performance and a more modern build process while maintaining all the original functionality.