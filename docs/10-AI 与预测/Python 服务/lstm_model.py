"""
LSTM 深度学习时间序列预测模型
适用于长期预测 (1-3 月),擅长捕捉复杂非线性模式

作者：AI Assistant
创建日期：2026-04-11
"""

import numpy as np
import pandas as pd
from tensorflow.keras.models import Sequential
from tensorflow.keras.layers import LSTM, Dense, Dropout
from tensorflow.keras.optimizers import Adam
from sklearn.preprocessing import MinMaxScaler
from sklearn.metrics import mean_absolute_error, mean_squared_error
from loguru import logger
import warnings
warnings.filterwarnings("ignore")


class LSTMModel:
    """LSTM 深度学习时间序列预测模型"""
    
    def __init__(self, 
                 lookback=60,
                 units=50,
                 dropout_rate=0.2,
                 learning_rate=0.001):
        """
        初始化 LSTM 模型
        
        Args:
            lookback: 回溯窗口大小 (用过去多少天预测未来)
            units: LSTM 单元数
            dropout_rate: Dropout 比率 (防止过拟合)
            learning_rate: 学习率
        """
        self.lookback = lookback
        self.units = units
        self.dropout_rate = dropout_rate
        self.learning_rate = learning_rate
        
        self.model = None
        self.scaler = MinMaxScaler(feature_range=(0, 1))
        self.history_data = None
        
        logger.info(f"初始化 LSTM 模型：lookback={lookback}, units={units}")
    
    def prepare_sequences(self, data):
        """
        准备序列数据
        
        Args:
            data: 原始数据列表
            
        Returns:
            X (samples, lookback, features), y (samples,)
        """
        X, y = [], []
        
        for i in range(len(data) - self.lookback):
            X.append(data[i:i + self.lookback])
            y.append(data[i + self.lookback])
        
        return np.array(X), np.array(y)
    
    def fit(self, historical_data, epochs=100, batch_size=32, validation_split=0.2):
        """
        训练 LSTM 模型
        
        Args:
            historical_data: 历史数据列表
            epochs: 训练轮数
            batch_size: 批次大小
            validation_split: 验证集比例
            
        Returns:
            self
        """
        try:
            logger.info(f"开始训练 LSTM 模型，数据量：{len(historical_data)}")
            
            # 数据预处理
            if isinstance(historical_data, list):
                data = np.array(historical_data).reshape(-1, 1)
            else:
                data = historical_data.values.reshape(-1, 1)
            
            # 归一化
            self.history_data = data
            scaled_data = self.scaler.fit_transform(data)
            
            # 准备序列
            X, y = self.prepare_sequences(scaled_data)
            
            # 重塑输入形状 (samples, timesteps, features)
            X = X.reshape(X.shape[0], X.shape[1], 1)
            
            logger.info(f"序列数据形状：X={X.shape}, y={y.shape}")
            
            # 构建模型
            self.model = Sequential([
                LSTM(
                    self.units,
                    activation='relu',
                    input_shape=(self.lookback, 1),
                    return_sequences=False
                ),
                Dropout(self.dropout_rate),
                Dense(32, activation='relu'),
                Dropout(self.dropout_rate / 2),
                Dense(1)
            ])
            
            # 编译模型
            optimizer = Adam(learning_rate=self.learning_rate)
            self.model.compile(optimizer=optimizer, loss='mse')
            
            # 训练模型
            logger.info(f"开始训练：epochs={epochs}, batch_size={batch_size}")
            
            history = self.model.fit(
                X, y,
                epochs=epochs,
                batch_size=batch_size,
                validation_split=validation_split,
                verbose=1,
                shuffle=False
            )
            
            logger.info(f"LSTM 模型训练完成，最终损失：{history.history['loss'][-1]:.6f}")
            
            return self
            
        except Exception as e:
            logger.error(f"LSTM 模型训练失败：{str(e)}")
            raise
    
    def predict(self, historical_data=None, horizon=7):
        """
        预测未来 N 步
        
        Args:
            historical_data: 历史数据 (可选，如果为 None 则使用训练数据)
            horizon: 预测步数
            
        Returns:
            预测结果列表
        """
        if self.model is None:
            raise ValueError("模型未训练，请先调用 fit() 方法")
        
        try:
            logger.info(f"开始预测未来 {horizon} 步")
            
            # 使用历史数据或训练数据
            if historical_data is not None:
                if isinstance(historical_data, list):
                    data = np.array(historical_data).reshape(-1, 1)
                else:
                    data = historical_data.values.reshape(-1, 1)
                
                # 归一化
                scaled_data = self.scaler.transform(data)
            else:
                scaled_data = self.scaler.transform(self.history_data)
            
            # 递归预测
            predictions = []
            current_input = scaled_data[-self.lookback:].reshape(1, self.lookback, 1)
            
            for _ in range(horizon):
                # 预测下一步
                pred_scaled = self.model.predict(current_input, verbose=0)[0, 0]
                
                # 反归一化
                pred = self.scaler.inverse_transform([[pred_scaled]])[0, 0]
                predictions.append(pred)
                
                # 更新输入 (滚动预测)
                current_input = np.roll(current_input, -1, axis=1)
                current_input[0, -1, 0] = pred_scaled
            
            forecast = [round(float(p), 2) for p in predictions]
            
            logger.info(f"LSTM 预测完成：{forecast}")
            
            return forecast
            
        except Exception as e:
            logger.error(f"LSTM 预测失败：{str(e)}")
            raise
    
    def evaluate(self, actual_values):
        """
        评估模型性能
        
        Args:
            actual_values: 实际值列表
            
        Returns:
            评估指标字典
        """
        if len(actual_values) == 0 or self.model is None:
            return {}
        
        try:
            # 使用测试集评估
            if isinstance(actual_values, list):
                actual = np.array(actual_values).reshape(-1, 1)
            else:
                actual = actual_values.values.reshape(-1, 1)
            
            # 归一化
            scaled_actual = self.scaler.transform(actual)
            
            # 准备输入
            if len(self.history_data) >= self.lookback:
                X_test = self.history_data[-self.lookback:].reshape(1, self.lookback, 1)
            else:
                # 数据不足时使用填充
                padding = np.zeros((self.lookback - len(self.history_data), 1))
                X_test = np.vstack([padding, self.history_data]).reshape(1, self.lookback, 1)
            
            # 预测
            predicted_scaled = self.model.predict(X_test, verbose=0)
            predicted = self.scaler.inverse_transform(predicted_scaled)
            
            # 计算指标
            mae = mean_absolute_error(actual, predicted)
            mse = mean_squared_error(actual, predicted)
            rmse = np.sqrt(mse)
            mape = np.mean(np.abs((actual - predicted) / actual)) * 100
            
            metrics = {
                'mae': round(float(mae), 4),
                'mse': round(float(mse), 4),
                'rmse': round(float(rmse), 4),
                'mape': round(float(mape), 2),
                'accuracy': round((1 - float(mape) / 100) * 100, 2)
            }
            
            logger.info(f"LSTM 模型评估结果：{metrics}")
            
            return metrics
            
        except Exception as e:
            logger.error(f"LSTM 模型评估失败：{str(e)}")
            return {}
    
    def save_model(self, filepath):
        """
        保存模型到磁盘
        
        Args:
            filepath: 文件路径
        """
        if self.model is None:
            raise ValueError("模型未训练")
        
        try:
            # 保存 Keras 模型
            self.model.save(filepath + '.h5')
            
            # 保存 scaler
            import joblib
            joblib.dump(self.scaler, filepath + '_scaler.pkl')
            
            logger.info(f"模型已保存到：{filepath}")
            
        except Exception as e:
            logger.error(f"保存模型失败：{str(e)}")
            raise
    
    def load_model(self, filepath):
        """
        从磁盘加载模型
        
        Args:
            filepath: 文件路径
            
        Returns:
            self
        """
        try:
            from tensorflow.keras.models import load_model
            import joblib
            
            # 加载模型
            self.model = load_model(filepath + '.h5')
            
            # 加载 scaler
            self.scaler = joblib.load(filepath + '_scaler.pkl')
            
            logger.info(f"模型已从 {filepath} 加载")
            
            return self
            
        except Exception as e:
            logger.error(f"加载模型失败：{str(e)}")
            raise


# 使用示例
if __name__ == "__main__":
    # 模拟历史销售数据 (带趋势和季节性)
    np.random.seed(42)
    n_days = 200
    trend = np.linspace(100, 300, n_days)
    seasonal = 30 * np.sin(np.arange(n_days) * 2 * np.pi / 7)  # 周季节性
    noise = np.random.randn(n_days) * 15
    sales = trend + seasonal + noise
    
    # 创建并训练模型
    model = LSTMModel(
        lookback=60,
        units=50,
        dropout_rate=0.2,
        learning_rate=0.001
    )
    
    model.fit(sales, epochs=100, batch_size=32)
    
    # 预测未来 7 天
    forecast = model.predict(horizon=7)
    print(f"LSTM 未来 7 天预测：{forecast}")
    
    # 模型评估
    metrics = model.evaluate(sales[-7:])
    print(f"模型评估：{metrics}")
    
    # 保存模型
    # model.save_model('lstm_sales_model')
