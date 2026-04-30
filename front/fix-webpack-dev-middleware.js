#!/usr/bin/env node
/**
 * Fix for webpack-dev-middleware v3.7.2 bug
 * Issue: Cannot read properties of undefined (reading 'range')
 * This script patches the handleRangeHeaders function to check if req and req.headers exist
 */

const fs = require('fs');
const path = require('path');

const filePath = path.join(
  __dirname,
  'node_modules/@angular-devkit/build-angular/node_modules/webpack-dev-middleware/lib/util.js'
);

try {
  let content = fs.readFileSync(filePath, 'utf8');
  
  // Check if already patched
  if (content.includes('if (req && req.headers && req.headers.range)')) {
    console.log('✓ webpack-dev-middleware already patched');
    process.exit(0);
  }
  
  // Apply the patch
  content = content.replace(
    'if (req.headers.range) {',
    'if (req && req.headers && req.headers.range) {'
  );
  
  fs.writeFileSync(filePath, content, 'utf8');
  console.log('✓ Fixed webpack-dev-middleware v3.7.2 - range headers handling');
  process.exit(0);
} catch (error) {
  console.error('Error patching webpack-dev-middleware:', error.message);
  // Don't fail npm install if the file doesn't exist yet
  process.exit(0);
}
