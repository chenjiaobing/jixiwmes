#!/usr/bin/env node

/**
 * 代码风格检查工具
 * 用于检查和修复 baseuniapp 和 rbWeb 项目的代码风格问题
 */

const fs = require('fs');
const path = require('path');

// 项目根目录
const projectRoot = __dirname;

// 项目目录
const projects = [
  'baseuniapp',
  'rbWeb'
];

// 文件类型
const fileTypes = [
  '.vue',
  '.js',
  '.jsx',
  '.ts',
  '.tsx'
];

// 检查组件命名
function checkComponentNaming() {
  console.log('检查组件命名...');
  
  projects.forEach(project => {
    const componentsPath = path.join(projectRoot, project, project === 'rbWeb' ? 'src/components' : 'components');
    
    if (fs.existsSync(componentsPath)) {
      const components = fs.readdirSync(componentsPath, { withFileTypes: true });
      
      components.forEach(component => {
        if (component.isDirectory()) {
          // 检查目录名
          if (!/^[A-Z][a-zA-Z0-9]*$/.test(component.name)) {
            console.log(`警告: ${project}/components/${component.name} 目录名应使用 PascalCase`);
          }
          
          // 检查目录内的组件文件
          const componentFiles = fs.readdirSync(path.join(componentsPath, component.name));
          componentFiles.forEach(file => {
            if (file.endsWith('.vue')) {
              if (!/^[A-Z][a-zA-Z0-9]*\.vue$/.test(file)) {
                console.log(`警告: ${project}/components/${component.name}/${file} 文件名应使用 PascalCase`);
              }
            }
          });
        } else if (component.name.endsWith('.vue')) {
          // 检查根目录下的组件文件
          if (!/^[A-Z][a-zA-Z0-9]*\.vue$/.test(component.name)) {
            console.log(`警告: ${project}/components/${component.name} 文件名应使用 PascalCase`);
          }
        }
      });
    }
  });
}

// 检查目录命名
function checkDirectoryNaming() {
  console.log('检查目录命名...');
  
  projects.forEach(project => {
    const srcPath = path.join(projectRoot, project, project === 'rbWeb' ? 'src' : '');
    
    if (fs.existsSync(srcPath)) {
      checkDirectory(srcPath, project);
    }
  });
}

function checkDirectory(dirPath, project) {
  const items = fs.readdirSync(dirPath, { withFileTypes: true });
  
  items.forEach(item => {
    if (item.isDirectory()) {
      // 检查目录名
      if (!/^[a-z][a-z0-9]*(-[a-z0-9]+)*$/.test(item.name)) {
        console.log(`警告: ${project}/${path.relative(path.join(projectRoot, project), dirPath)}/${item.name} 目录名应使用 kebab-case`);
      }
      
      // 递归检查子目录
      checkDirectory(path.join(dirPath, item.name), project);
    }
  });
}

// 检查文件命名
function checkFileNaming() {
  console.log('检查文件命名...');
  
  projects.forEach(project => {
    const srcPath = path.join(projectRoot, project, project === 'rbWeb' ? 'src' : '');
    
    if (fs.existsSync(srcPath)) {
      checkFiles(srcPath, project);
    }
  });
}

function checkFiles(dirPath, project) {
  const items = fs.readdirSync(dirPath, { withFileTypes: true });
  
  items.forEach(item => {
    if (item.isDirectory()) {
      // 递归检查子目录
      checkFiles(path.join(dirPath, item.name), project);
    } else if (fileTypes.includes(path.extname(item.name))) {
      // 检查文件名
      const ext = path.extname(item.name);
      const name = path.basename(item.name, ext);
      
      // 组件文件使用 PascalCase
      if (ext === '.vue' && !/^[A-Z][a-zA-Z0-9]*$/.test(name)) {
        console.log(`警告: ${project}/${path.relative(path.join(projectRoot, project), dirPath)}/${item.name} 组件文件名应使用 PascalCase`);
      }
      // 工具文件使用 camelCase
      else if (ext === '.js' && !/^[a-z][a-zA-Z0-9]*$/.test(name)) {
        console.log(`警告: ${project}/${path.relative(path.join(projectRoot, project), dirPath)}/${item.name} 工具文件名应使用 camelCase`);
      }
    }
  });
}

// 运行检查
function runChecks() {
  console.log('开始检查代码风格...\n');
  
  checkComponentNaming();
  console.log('');
  
  checkDirectoryNaming();
  console.log('');
  
  checkFileNaming();
  
  console.log('\n代码风格检查完成！');
}

// 运行检查
runChecks();