const initPrinter=  () => {
	let deviceList = [];
	var main = plus.android.runtimeMainActivity();
	var Context = plus.android.importClass("android.content.Context");
	var BManager = main.getSystemService(Context.BLUETOOTH_SERVICE);
	plus.android.importClass(BManager);
	var BAdapter = BManager.getAdapter();
	plus.android.importClass(BAdapter);
	var lists = BAdapter.getBondedDevices();
	plus.android.importClass(lists);
	var iterator = lists.iterator();
	plus.android.importClass(iterator);
	while (iterator.hasNext()) {
		var d = iterator.next();
		plus.android.importClass(d);
		var temp = {
			name: d.getName(),
			address: d.getAddress(),
			status: d.getBondState(),
			uuids: d.getUuids(),
			op: d
		};
		deviceList.push(temp);
	}
	console.log(deviceList)
	return deviceList
}

const printSomething =  (dev, arr) => {
	var main = plus.android.runtimeMainActivity();
	var BluetoothAdapter = plus.android.importClass("android.bluetooth.BluetoothAdapter");
	var UUID = plus.android.importClass("java.util.UUID");
	var uuid = UUID.fromString("00001101-0000-1000-8000-00805F9B34FB");
	var BAdapter = BluetoothAdapter.getDefaultAdapter();
	var device = BAdapter.getRemoteDevice(dev.address);
	plus.android.importClass(device);
	var bluetoothSocket = device.createInsecureRfcommSocketToServiceRecord(uuid);
	plus.android.importClass(bluetoothSocket);
	if (!bluetoothSocket.isConnected()) {
		bluetoothSocket.connect();
		if (bluetoothSocket.isConnected()) {
			var outputStream = bluetoothSocket.getOutputStream();
			plus.android.importClass(outputStream);
			printTest(outputStream,arr);
			bluetoothSocket.close();
			if (!bluetoothSocket.isConnected()) {}
		} else {
			uni.showToast({
				title: '设备连接失败',
				icon: 'error',
				duration: 2000
			});
		}
	}
}

const printTest = (outputStream,arr) => {
	var that = this;
	arr.map(item=>{
		var arrayBuffer = plus.android.invoke(item, 'getBytes', 'gbk');
		outputStream.write(arrayBuffer);
		outputStream.flush();
	})
}

export default {
	initPrinter,
	printSomething
}
