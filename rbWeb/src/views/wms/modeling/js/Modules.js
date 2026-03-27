import * as THREE from 'three'
import $ from 'jquery'

import { FontLoader } from 'three/examples/jsm/loaders/FontLoader.js'
import { TextGeometry } from 'three/examples/jsm/geometries/TextGeometry.js'
import { MeshBasicMaterial } from 'three';
// import { TextGeometry } from 'three/examples/jsm/nodes/materials/eshBasicNodeMaterial.js'
//模型材质信息
var planeMat, RackMat, RackMat2, CargoMat, LineMat, RollTexture, RollMat;
//库区信息
var storageZoneSize = 0, storageZoneList = [];
//货架信息
var shelfSize = 0, shelfList = [];
//货位信息
var storageUnitSize = 0, storageUnitList = [];
//货物信息
var cargoSize = 0, cargoList = [], CargosExist;

//创建库区对象
function storageZone(StorageZoneId, StorageZoneName,
    coordinateX, coordinateZ,
    width, length,
    textColor, fontSize, textposition) {
    this.StorageZoneId = StorageZoneId;
    this.StorageZoneName = StorageZoneName;
    this.coordinateX = coordinateX;
    this.coordinateZ = coordinateZ;
    this.width = width;
    this.length = length;
    this.textColor = textColor;
    this.fontSize = fontSize;
    this.textposition = textposition;
}

//根据库区编码获取库区对象
function getStorageZoneById(StorageZoneId) {
    for (var i = 0; i < storageZoneSize; i++) {
        if (storageZoneList[i].StorageZoneId == StorageZoneId) {
            return storageZoneList[i];
        }
    }
}

//创建货架对象
function shelf(storageZoneId, shelfId, shelfName,
    planeLength, planeWidth, planeHeight,
    holderLength, holderWidth, holderHeight,
    positionX, positionY, positionZ,
    layerNum, columnNum) {
    this.storageZoneId = storageZoneId;
    this.shelfId = shelfId;
    this.shelfName = shelfName;
    this.planeLength = planeLength;
    this.planeWidth = planeWidth;
    this.planeHeight = planeHeight;
    this.holderLength = holderLength;
    this.holderWidth = holderWidth;
    this.holderHeight = holderHeight;
    this.positionX = positionX;
    this.positionY = positionY;
    this.positionZ = positionZ;
    this.layerNum = layerNum;
    this.columnNum = columnNum;
}

//根据货架编码获取货架对象
function getShelfById(shelfId) {
    for (var i = 0; i < shelfList.length; i++) {
        if (shelfList[i].shelfId == shelfId) {
            return shelfList[i];
        }
    }
}

//创建货位对象
function storageUnit(storageZoneId, shelfId, shelfName,
    inLayerNum, inColumnNum,
    positionX, positionY, positionZ, storageUnitId) {
    this.storageZoneId = storageZoneId;
    this.shelfId = shelfId;
    this.shelfName = shelfName;
    this.inLayerNum = inLayerNum;
    this.inColumnNum = inColumnNum;
    this.positionX = positionX;
    this.positionY = positionY;
    this.positionZ = positionZ;
    this.storageUnitId = storageUnitId;
}

//根据货架ID、层数、列数获取货位对象
function getStorageUnitById(shelfId) {
    for (var i = 0; i < storageUnitSize; i++) {
        if (storageUnitList[i].shelfId == shelfId) {
            return storageUnitList[i];
        }
    }
}

//根据库位编码获取货位对象
function getStorageUnitByUnitId(storageUnitId) {
    for (var i = 0; i < storageUnitSize; i++) {
        if (storageUnitList[i].storageUnitId == storageUnitId) {
            return storageUnitList[i];
        }
    }
}

//创建货物对象
function cargo(batchNo, prodBatchNo, inBatchNo,
    matId, matClassId, matName,
    qty, qtyUom, qty2,
    warehouseId, storageZoneId, storageUnitId,
    positionX, positionY, positionZ,
    length, width, height) {
    this.batchNo = batchNo;
    this.prodBatchNo = prodBatchNo;
    this.inBatchNo = inBatchNo;
    this.matId = matId;
    this.matClassId = matClassId;
    this.matName = matName;
    this.qtyUom = qtyUom;
    this.qty2 = qty2;
    this.warehouseId = warehouseId;
    this.storageZoneId = storageZoneId;
    this.storageUnitId = storageUnitId;
    this.positionX = positionX;
    this.positionY = positionY;
    this.positionZ = positionZ;
    this.length = length;
    this.width = width;
    this.height = height;
}

/** 初始化材质信息 */
function initMat() {
    planeMat = new THREE.MeshLambertMaterial();
    RackMat = new THREE.MeshLambertMaterial();
    RackMat2 = new THREE.MeshPhongMaterial({ color: 0x1C86EE });
    CargoMat = new THREE.MeshLambertMaterial();
    LineMat = new THREE.MeshLambertMaterial();
    RollMat = new THREE.MeshLambertMaterial();

    new THREE.TextureLoader().load('/static/ThreeJs/images/plane.png', function (map) {
        planeMat.map = map;
        planeMat.transparent = true;
        planeMat.opacity = 0.8;
        planeMat.needsUpdate = true;
    });
    new THREE.TextureLoader().load("/static/ThreeJs/images/rack.png", function (map) {
        RackMat.map = map;
        RackMat.needsUpdate = true;
    });
    new THREE.TextureLoader().load("/static/ThreeJs/images/box.png", function (map) {
        CargoMat.map = map;
        CargoMat.needsUpdate = true;
    });
    new THREE.TextureLoader().load("/static/ThreeJs/images/line.png", function (map) {
        LineMat.map = map;
        LineMat.needsUpdate = true;
    });
    RollTexture = new THREE.TextureLoader().load("/static/ThreeJs/images/biaoyu.png", function (map) {
        RollMat.map = map;
        RollMat.needsUpdate = true;
        RollMat.transparent = true;
        RollMat.side = THREE.DoubleSide;
    });
    RollTexture.wrapS = THREE.RepeatWrapping;
    RollTexture.wrapT = THREE.RepeatWrapping;
}

//region 放置天空盒
function addSkybox(size, scene) {
    urls = [
        '/static/ThreeJs/images/skybox/远山_RT.jpg', // right
        '/static/ThreeJs/images/skybox/远山_LF.jpg', // left
        '/static/ThreeJs/images/skybox/远山_UP.jpg', // top
        '/static/ThreeJs/images/skybox/远山_DN.jpg', // bottom
        '/static/ThreeJs/images/skybox/远山_BK.jpg', // back
        '/static/ThreeJs/images/skybox/远山_FR.jpg'  // front
    ];
    var skyboxCubemap = new THREE.CubeTextureLoader().load(urls);
    skyboxCubemap.format = THREE.RGBFormat;

    var skyboxShader = THREE.ShaderLib['cube'];
    skyboxShader.uniforms['tCube'].value = skyboxCubemap;
    var obj = new THREE.Mesh(
        new THREE.BoxGeometry(size, size, size),
        new THREE.ShaderMaterial({
            fragmentShader: skyboxShader.fragmentShader,
            vertexShader: skyboxShader.vertexShader,
            uniforms: skyboxShader.uniforms,
            depthWrite: false,
            side: THREE.BackSide
        })
    );
    scene.add(obj);
}
//endregion

//region 滚动的物体
function addRollPlane(scene) {
    var geometry = new THREE.PlaneGeometry(400, 20);
    var obj = new THREE.Mesh(geometry, RollMat);
    obj.position.set(0, 150, -690);
    scene.add(obj);
}
//endregion

//region 放置视频面板
function addVideoPlane(x, y, z, width, length, scene, videoId) {
    var planeGeometry = new THREE.PlaneGeometry(width, length);
    var material = new THREE.MeshPhongMaterial();
    material.side = THREE.DoubleSide;
    var video = document.getElementById(videoId);
    var texture = new THREE.VideoTexture(video);
    texture.minFilter = THREE.LinearFilter;
    texture.magFilter = THREE.LinearFilter;
    texture.format = THREE.RGBFormat;
    material.map = texture;
    var mesh = new THREE.Mesh(planeGeometry, material);
    mesh.position.set(x, y, z);
    scene.add(mesh);
}
//endregion

//region 矩形区域
function addPlane(x, z, width, length, scene,code,onC) {
    var lineWidth = 20
    var geometry = new THREE.PlaneGeometry(lineWidth, length);
    // var obj = new THREE.Mesh(geometry, new MeshBasicMaterial({
    //     color: 0xffff00
    // }));
    var obj = new THREE.Mesh(geometry, LineMat);
    obj.position.set(x, 10, z);
    obj.rotation.x = -Math.PI / 2.0;
    var obj2 = obj.clone();
    obj2.translateX(width);
    var geometry2 = new THREE.PlaneGeometry(lineWidth, width);
    var obj3 = new THREE.Mesh(geometry2, LineMat);
    obj3.position.set(x + width / 2, 10, z - length / 2 + lineWidth / 2);
    obj3.rotation.x = -Math.PI / 2.0;
    obj3.rotation.z = -Math.PI / 2.0;
    var obj4 = obj3.clone();
    obj4.translateX(length - lineWidth);
    if(!onC){
        var geometry2 = new THREE.PlaneGeometry(width, length);
        var obj5 = new THREE.Mesh(geometry2, new MeshBasicMaterial({
            color: 0xff0000,
            transparent: true,
            opacity: 0,
        }));
        obj5.position.set(x, 13, z);
        obj5.rotation.x = -Math.PI / 2.0;
        obj5.name = '库区-'+code;
        var group2 = new THREE.Group();
        group2.add(obj5);
        scene.add(group2);
    }
    var group = new THREE.Group();
    group.add(obj);
    group.add(obj2);
    group.add(obj3);
    group.add(obj4);
    group.translateX(-width / 2);
    scene.add(group);
}
//endregion

//region 库区
/** 放置虚线框区域和库区名称 */
function addArea(x, z, width, length, scene, name,code, textColor, font_size, textposition,onC) {
    addPlane(x, z, width, length, scene,code,onC);
    new FontLoader().load('/static/ThreeJs/FZYaoTi_Regular.json', function (font) {
        //加入立体文字
        var text = new TextGeometry(name, {
            // 设定文字字体
            font: font,
            //尺寸
            size: font_size,
            //厚度
            height: 10
        });
        text.computeBoundingBox();
        //3D文字材质
        var m = new THREE.MeshStandardMaterial({ color: "#" + textColor });
        var mesh = new THREE.Mesh(text, m)
        if (textposition == "左对齐") {
            mesh.position.x = x - width / 2 + 10;
        } else if (textposition == "居中") {
            mesh.position.x = x - 40;
        } else if (textposition == "右对齐") {
            mesh.position.x = x + width / 2 - 60;
        }
        mesh.position.y = 10;
        mesh.position.z = z + length / 2 - 40;
        mesh.rotation.x = -Math.PI / 2.0;
        scene.add(mesh);
    });
}
//endregion

//region 货架货位

/** 放置单层货架 */
/** x,y,z 整个模型在场景中的位置 */
/** plane_x,plane_y,plane_z 货架板面的长高宽 */
/** holder_x,holder_y,holder_z 货架支架的长高宽 */
/** scene,name,num 要添加的场景,货架的名字,单层货架的库位数量 */
function addRack(x, y, z, plane_x, plane_y, plane_z, holder_x, holder_y, holder_z, scene, name, num) {
    var plane = new THREE.BoxGeometry(plane_x, plane_y, plane_z / num);
    var gz = [];
    for (var i = 0; i < num; i++) {
        gz.push(z + plane_z / num / 2 + (plane_z / num) * i);
        var obj = new THREE.Mesh(plane, RackMat);
        obj.position.set(x, y, gz[i]);
        var storageUnitId = name;

        //添加货位
        var storageUnit_obj = new storageUnit(
            '',
            storageUnitId,
            '',
            '',
            '',
            x, y, gz[i], storageUnitId);
        storageUnitList.push(storageUnit_obj);
        storageUnitSize++;
        var Unit = getStorageUnitById(storageUnitId);
        obj.name = Unit.storageUnitId;
        scene.add(obj);
    }

    var holder = new THREE.BoxGeometry(holder_x, holder_y, holder_z);
    var obj2 = new THREE.Mesh(holder, RackMat2, 0);
    var obj3 = new THREE.Mesh(holder, RackMat2, 0);
    var obj4 = new THREE.Mesh(holder, RackMat2, 0);
    var obj5 = new THREE.Mesh(holder, RackMat2, 0);

    obj2.position.set(x - plane_x / 2 + holder_x / 2, y - holder_y / 2 - plane_y / 2, z + holder_z / 2);
    obj3.position.set(x + plane_x / 2 - holder_x / 2, y - holder_y / 2 - plane_y / 2, z + holder_z / 2);
    obj4.position.set(x - plane_x / 2 + holder_x / 2, y - holder_y / 2 - plane_y / 2, z + plane_z - holder_z / 2);
    obj5.position.set(x + plane_x / 2 - holder_x / 2, y - holder_y / 2 - plane_y / 2, z + plane_z - holder_z / 2);
    scene.add(obj2); scene.add(obj3); scene.add(obj4); scene.add(obj5);
}

/** 放置一叠货架 */
/** stack_num 货架的叠数 */
function addStackOfRack(x, y, z, plane_x, plane_y, plane_z, holder_x, holder_y, holder_z, scene, name, num, stack_num) {
    for (var i = 0; i < stack_num; i++) {
        addRack(x, y * (i + 1), z, plane_x, plane_y, plane_z, holder_x, holder_y, holder_z, scene, name + "-" + (i + 1), num);
    }
}

/** 根据3D库图货架配置表添加货架 */
function addShelf(shelf_obj) {
    // shelfSize = shelf_list.length
    shelfList.push(shelf_obj)
    // shelf_list.map((item, index) => {
    //     var shelf_obj = new shelf(
    //         'Z1',
    //         item.shelfId,
    //         item.shelfName,
    //         item.planeLength, // 货架板面长度
    //         item.planeWidth,  // 货架板面宽度
    //         item.planeHeight, // 货架板面高度
    //         item.holderLength, // 支架长度
    //         item.holderWidth,  // 支架宽度
    //         item.holderHeight, // 支架高度
    //         item.x,
    //         item.y,
    //         item.z,
    //         item.layerNum, // 货架层数
    //         item.columnNum); // 货架每层列数
    //     shelfList.push(shelf_obj)
    //     addRack(
    //         item.x,
    //         item.y,
    //         item.z,
    //         item.planeLength,
    //         item.planeHeight,
    //         item.planeWidth,
    //         item.holderLength,
    //         item.holderHeight,
    //         item.holderWidth,
    //         scene,
    //         item.shelfId,
    //         1);
    // })
}

//region 货物
/** 放置单个货物 */
function addCargo(x, y, z, box_x, box_y, box_z, scene, name) {
    var geometry = new THREE.BoxGeometry(box_x, box_y, box_z);
    var obj = new THREE.Mesh(geometry, CargoMat);
    obj.position.set(x, y, z);
    obj.name = name;
    scene.add(obj);
}

/** 添加单个货位上的货物 */
function addOneUnitCargos(shelfId, inLayerNum, inColumnNum, boxLong, boxWidth, boxHieght, scene) {
    // var storageUnit = getStorageUnitById(shelfId,inLayerNum,inColumnNum);
    var storageUnit = getStorageUnitById(shelfId);
    var shelf = getShelfById(storageUnit.shelfId);
    var storageUnitid = storageUnit.storageUnitId;
    var x = storageUnit.positionX;
    var y = storageUnit.positionY + boxHieght / 2 + shelf.planeHeight / 2;
    var z = storageUnit.positionZ;
    addCargo(x, y, z, boxLong, boxHieght, boxWidth, scene, storageUnitid)
}

export default {
    storageZone,
    getStorageZoneById,
    shelf,
    getShelfById,
    storageUnit,
    getStorageUnitById,
    getStorageUnitByUnitId,
    cargo,
    initMat,
    addSkybox,
    addRollPlane,
    addVideoPlane,
    addPlane,
    addArea,
    addRack,
    addStackOfRack,
    addShelf,
    addCargo,
    addOneUnitCargos,
}
//endregion
