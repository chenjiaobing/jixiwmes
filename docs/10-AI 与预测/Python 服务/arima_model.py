"""
ARIMA 时间序列预测模型
适用于短期预测 (1-4 周),对趋势变化敏感

作者：AI Assistant
创建日期：2026-04-11
"""

import numpy as np
import pandas as pd
from statsmodels.tsa.arima.model import ARIMA
from sklearn.metrics import mean_absolute_error, mean_squared_error
from loguru import logger
import warnings
warnings.filterwarnings("ignore")


class ARIMAModel:
    """ARIMA 时间序列预测模型"""
    
    def __init__(self, order=(2, 1, 2), seasonal=False):
        """
        初始化 ARIMA 模型
        
        Args:
            order: (p, d, q) 参数
                p: 自回归项数
                d: 差分阶数
                q: 移动平均项数
            seasonal: 是否使用季节性模型
        """
        self.order = order
        self.seasonal = seasonal
        self.model = None
        self.results = None
        self.history = []
        
        logger.info(f"初始化 ARIMA 模型：order={order}, seasonal={seasonal}")
    
    def fit(self, historical_data):
        """
        训练模型
        
        Args:
            historical_data: 历史数据列表或 Series
            
        Returns:
            self
        """
        try:
            # 数据预处理
            if isinstance(historical_data, list):
                data = pd.Series(historical_data)
            else:
                data = historical_data.copy()
            
            # 处理缺失值
            data = data.fillna(method='ffill').fillna(method='bfill')
            
            # 训练模型
            logger.info(f"开始训练 ARIMA 模型，数据量：{len(data)}")
            
            if self.seasonal:
                # 季节性 ARIMA (SARIMAX)
                from statsmodels.tsa.statespace.sarimax import SARIMAX
                self.model = SARIMAX(
                    data,
                    order=self.order,
                    seasonal_order=(1, 1, 1, 7),  # 周季节性
                    enforce_stationarity=False,
                    enforce_invertibility=False
                )
            else:
                # 标准 ARIMA
                self.model = ARIMA(
                    data,
                    order=self.order,
                    enforce_stationarity=False,
                    enforce_invertibility=False
                )
            
            self.results = self.model.fit()
            self.history = data.tolist()
            
            logger.info(f"ARIMA 模型训练完成，AIC: {self.results.aic:.2f}")
            
            return self
            
        except Exception as e:
            logger.error(f"ARIMA 模型训练失败：{str(e)}")
            raise
    
    def predict(self, steps=7):
        """
        预测未来 N 步
        
        Args:
            steps: 预测步数
            
        Returns:
            预测结果列表
        """
        if self.results is None:
            raise ValueError("模型未训练，请先调用 fit() 方法")
        
        try:
            logger.info(f"开始预测未来 {steps} 步")
            
            # 动态预测
            forecast = []
            current_history = self.history.copy()
            
            for _ in range(steps):
                # 使用当前历史进行预测
                temp_model = ARIMA(current_history, order=self.order)
                temp_results = temp_model.fit()
                
                # 预测下一步
                next_value = temp_results.forecast(steps=1)[0]
                forecast.append(next_value)
                
                # 将预测值添加到历史中 (递归预测)
                current_history.append(next_value)
            
            logger.info(f"预测完成：{forecast}")
            
            return forecast
            
        except Exception as e:
            logger.error(f"ARIMA 预测失败：{str(e)}")
            raise
    
    def evaluate(self, actual_values):
        """
        评估模型性能
        
        Args:
            actual_values: 实际值列表
            
        Returns:
            评估指标字典
        """
        if len(actual_values) == 0:
            return {}
        
        # 使用历史数据进行回测
        train_size = int(len(self.history) * 0.8)
        train_data = self.history[:train_size]
        test_data = self.history[train_size:]
        
        if len(test_data) == 0:
            return {}
        
        # 在训练集上重新训练
        temp_model = ARIMA(train_data, order=self.order)
        temp_results = temp_model.fit()
        
        # 预测测试集
        predictions = []
        for _ in range(len(test_data)):
            pred = temp_results.forecast(steps=1)[0]
            predictions.append(pred)
            # 更新模型 (使用实际值)
            temp_results = temp_model.extend([test_data[len(predictions)-1]]).fit()
        
        # 计算评估指标
        mae = mean_absolute_error(test_data, predictions)
        mse = mean_squared_error(test_data, predictions)
        rmse = np.sqrt(mse)
        mape = np.mean(np.abs((np.array(test_data) - np.array(predictions)) / np.array(test_data))) * 100
        
        metrics = {
            'mae': round(mae, 4),
            'mse': round(mse, 4),
            'rmse': round(rmse, 4),
            'mape': round(mape, 2),
            'accuracy': round((1 - mape / 100) * 100, 2)
        }
        
        logger.info(f"ARIMA 模型评估结果：{metrics}")
        
        return metrics
    
    def get_confidence_interval(self, steps=7, alpha=0.05):
        """
        获取预测置信区间
        
        Args:
            steps: 预测步数
            alpha: 显著性水平 (默认 95% 置信度)
            
        Returns:
            (lower_bound, upper_bound) 列表
        """
        if self.results is None:
            raise ValueError("模型未训练")
        
        try:
            # 获取预测标准误差
            forecast = self.predict(steps)
            
            # 计算残差标准差
            residuals = np.diff(self.history)
            std_err = np.std(residuals)
            
            # 计算置信区间 (正态分布假设)
            from scipy.stats import norm
            z_score = norm.ppf(1 - alpha / 2)
            
            confidence_intervals = []
            for i, pred in enumerate(forecast):
                # 随着预测步数增加，不确定性增大
                step_std = std_err * np.sqrt(i + 1)
                lower = pred - z_score * step_std
                upper = pred + z_score * step_std
                confidence_intervals.append({
                    'forecast': round(pred, 2),
                    'lower': round(max(0, lower), 2),  # 非负约束
                    'upper': round(upper, 2),
                    'confidence': round((1 - alpha) * 100, 2)
                })
            
            logger.info(f"置信区间计算完成")
            
            return confidence_intervals
            
        except Exception as e:
            logger.error(f"置信区间计算失败：{str(e)}")
            raise


# 使用示例
if __name__ == "__main__":
    # 模拟历史销售数据
    np.random.seed(42)
    historical_sales = [100 + i * 2 + np.random.randn() * 10 for i in range(30)]
    
    # 创建并训练模型
    model = ARIMAModel(order=(2, 1, 2))
    model.fit(historical_sales)
    
    # 预测未来 7 天
    forecast = model.predict(steps=7)
    print(f"未来 7 天预测：{forecast}")
    
    # 获取置信区间
    confidence_intervals = model.get_confidence_interval(steps=7)
    print(f"置信区间：{confidence_intervals}")
    
    # 模型评估
    metrics = model.evaluate([])
    print(f"模型评估：{metrics}")
