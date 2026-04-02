const generatePalletLabelPrintCommand = (data) => {
	const { 
		stackNo,
		supplierCode,
		supplierName,
		materialCode, 
		materialName, 
		batchNo, 
		imBatchNo, 
		quantity,
		currentDate,
		operator
	} = data;

	if (!stackNo || !materialCode || !materialName) {
		throw new Error('缺少必要字段：托盘码、物料编码或物料名称');
	}

	const printCommand = 
		"! 15 200 200 506 1\n" +
		"SIZE 60 mm,40 mm\n" +
		"GAP 2 mm,0 mm\n" +
		"DIRECTION 0,0\n" +
		"REFERENCE 0,0\n" +
		"OFFSET 0 mm\n" +
		"SETPEEL 0\n" +
		"SETCUTTER 0\n" +
		"SETPARTIALCUTTER 0\n" +
		"BARCODE QR 280 10 M 1 U 4\n" +
		"MA," + stackNo + "\n" +
		"ENDQR\n" +
		"SETMAG 0 1\n" +
		"SETBOLD 2\n" +
		"TEXT 5 0 10 10 托盘码\n" +
		"SETBOLD 1\n" +
		"TEXT 7 0 10 30 " + stackNo + "\n" +
		"SETBOLD 2\n" +
		"SETMAG 0 1\n" +
		"TEXT 5 0 10 55 供应商\n" +
		"SETBOLD 1\n" +
		"TEXT 6 0 10 70 " + supplierCode + " " + supplierName + "\n" +
		"SETBOLD 2\n" +
		"SETMAG 0 1\n" +
		"TEXT 5 0 10 95 物料编码\n" +
		"SETBOLD 1\n" +
		"TEXT 7 0 10 110 " + materialCode + "\n" +
		"SETBOLD 2\n" +
		"SETMAG 0 1\n" +
		"TEXT 5 0 10 135 物料名称\n" +
		"SETBOLD 1\n" +
		"TEXT 6 0 10 150 " + materialName + "\n" +
		"SETBOLD 2\n" +
		"SETMAG 0 1\n" +
		"TEXT 5 0 10 175 原厂批次\n" +
		"SETBOLD 1\n" +
		"TEXT 7 0 10 190 " + (batchNo || '') + "\n" +
		"SETBOLD 2\n" +
		"SETMAG 0 1\n" +
		"TEXT 5 0 10 215 生产日期\n" +
		"SETBOLD 1\n" +
		"TEXT 7 0 10 230 " + (imBatchNo || '') + "\n" +
		"SETBOLD 2\n" +
		"SETMAG 0 1\n" +
		"TEXT 5 0 10 255 收货数量\n" +
		"SETBOLD 1\n" +
		"TEXT 7 0 10 270 " + quantity + "\n" +
		"SETBOLD 2\n" +
		"SETMAG 0 1\n" +
		"TEXT 5 0 10 295 收货日期\n" +
		"SETBOLD 1\n" +
		"TEXT 7 0 10 310 " + (currentDate || '') + "\n" +
		"SETBOLD 2\n" +
		"SETMAG 0 1\n" +
		"TEXT 5 0 10 335 收货人员\n" +
		"SETBOLD 1\n" +
		"TEXT 7 0 10 350 " + (operator || '') + "\n" +
		"PRINT\n";

	return printCommand;
};

export default {
	generatePalletLabelPrintCommand
};
