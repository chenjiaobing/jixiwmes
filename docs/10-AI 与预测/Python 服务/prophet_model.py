"""
Prophet 季节性预测模型
适用于中期预测 (1-3 月),擅长处理季节性和节假日效应

作者：AI Assistant
创建日期：2026-04-11
"""

import numpy as np
import pandas as pd
from prophet import Prophet
from sklearn.metrics import mean_absolute_error, mean_squared_error
from loguru import logger
import warnings
warnings.filterwarnings("ignore")


class ProphetModel:
    """Prophet 时间序列预测模型"""
    
    def __init__(self, 
                 changepoint_prior_scale=0.05,
                 seasonality_mode='additive',
                 yearly_seasonality=True,
                 weekly_seasonality=True,
                 daily_seasonality=False):
        """
        初始化 Prophet 模型
        
        Args:
            changepoint_prior_scale: 变点先验尺度，控制趋势变化灵活性
            seasonality_mode: 季节性模式 ('additive' 或 'multiplicative')
            yearly_seasonality: 是否启用年度季节性
            weekly_seasonality: 是否启用周度季节性
            daily_seasonality: 是否启用日度季节性
        """
        self.changepoint_prior_scale = changepoint_prior_scale
        self.seasonality_mode = seasonality_mode
        self.yearly_seasonality = yearly_seasonality
        self.weekly_seasonality = weekly_seasonality
        self.daily_seasonality = daily_seasonality
        
        self.model = None
        self.future = None
        self.forecast = None
        self.history_df = None
        
        logger.info(f"初始化 Prophet 模型：seasonality_mode={seasonality_mode}")
    
    def prepare_data(self, historical_data, dates=None):
        """
        准备 Prophet 格式数据
        
        Args:
            historical_data: 历史数据列表
            dates: 日期列表 (可选)
            
        Returns:
            DataFrame with 'ds' and 'y' columns
        """
        if isinstance(historical_data, list):
            values = historical_data
        else:
            values = historical_data.tolist()
        
        # 生成日期 (如果没有提供)
        if dates is None:
            dates = pd.date_range(
                end=pd.Timestamp.today(),
                periods=len(values),
                freq='D'
            )
        
        # 创建 DataFrame
        df = pd.DataFrame({
            'ds': dates,
            'y': values
        })
        
        logger.info(f"数据准备完成，共 {len(df)} 条记录")
        
        return df
    
    def fit(self, historical_data, dates=None):
        """
        训练 Prophet 模型
        
        Args:
            historical_data: 历史数据
            dates: 日期列表
            
        Returns:
            self
        """
        try:
            # 准备数据
            self.history_df = self.prepare_data(historical_data, dates)
            
            logger.info(f"开始训练 Prophet 模型，数据量：{len(self.history_df)}")
            
            # 创建模型
            self.model = Prophet(
                changepoint_prior_scale=self.changepoint_prior_scale,
                seasonality_mode=self.seasonality_mode,
                yearly_seasonality=self.yearly_seasonality,
                weekly_seasonality=self.weekly_seasonality,
                daily_seasonality=self.daily_seasonality,
                interval_width=0.95  # 95% 置信区间
            )
            
            # 训练模型
            self.model.fit(self.history_df)
            
            logger.info("Prophet 模型训练完成")
            
            return self
            
        except Exception as e:
            logger.error(f"Prophet 模型训练失败：{str(e)}")
            raise
    
    def predict(self, periods=30, freq='D'):
        """
        预测未来 N 期
        
        Args:
            periods: 预测期数
            freq: 频率 ('D'-天，'W'-周，'M'-月)
            
        Returns:
            预测结果 DataFrame
        """
        if self.model is None:
            raise ValueError("模型未训练，请先调用 fit() 方法")
        
        try:
            logger.info(f"开始预测未来 {periods} 期")
            
            # 创建未来日期框架
            self.future = self.model.make_future_dataframe(periods=periods, freq=freq)
            
            # 进行预测
            self.forecast = self.model.predict(self.future)
            
            # 提取预测结果
            forecast_result = self.forecast.tail(periods)[['ds', 'yhat', 'yhat_lower', 'yhat_upper']]
            
            predictions = []
            for _, row in forecast_result.iterrows():
                predictions.append({
                    'date': row['ds'].strftime('%Y-%m-%d'),
                    'forecast': round(row['yhat'], 2),
                    'lower': round(max(0, row['yhat_lower']), 2),
                    'upper': round(row['yhat_upper'], 2),
                    'confidence': 95.0
                })
            
            logger.info(f"预测完成，共 {len(predictions)} 条记录")
            
            return predictions
            
        except Exception as e:
            logger.error(f"Prophet 预测失败：{str(e)}")
            raise
    
    def add_country_holidays(self, country_name='CN'):
        """
        添加国家节假日效应
        
        Args:
            country_name: 国家代码 ('CN'-中国，'US'-美国等)
        """
        if self.model is not None:
            self.model.add_country_holidays(country_name=country_name)
            logger.info(f"已添加 {country_name} 节假日效应")
    
    def add_regressor(self, name, prior_scale=None, mode=None):
        """
        添加额外回归变量 (如促销活动、价格等)
        
        Args:
            name: 回归变量名称
            prior_scale: 先验尺度
            mode: 模式 ('additive' 或 'multiplicative')
        """
        if self.model is not None:
            self.model.add_regressor(name, prior_scale=prior_scale, mode=mode)
            logger.info(f"已添加回归变量：{name}")
    
    def get_components(self):
        """
        获取预测组件分解 (趋势、季节性等)
        
        Returns:
            组件分解 DataFrame
        """
        if self.forecast is None:
            raise ValueError("请先进行预测")
        
        components = self.model.plot_components(self.forecast)
        return components
    
    def evaluate(self, actual_values):
        """
        评估模型性能
        
        Args:
            actual_values: 实际值列表
            
        Returns:
            评估指标字典
        """
        if len(actual_values) == 0 or self.forecast is None:
            return {}
        
        # 使用交叉验证评估
        from prophet.diagnostics import cross_validation, performance_metrics
        
        try:
            # 交叉验证
            df_cv = cross_validation(
                self.model,
                initial='365 days',
                period='30 days',
                horizon='30 days'
            )
            
            # 计算性能指标
            df_p = performance_metrics(df_cv)
            
            metrics = {
                'mae': round(df_p['mae'].mean(), 4),
                'rmse': round(df_p['rmse'].mean(), 4),
                'mape': round(df_p['mape'].mean() * 100, 2),
                'accuracy': round((1 - df_p['mape'].mean()) * 100, 2)
            }
            
            logger.info(f"Prophet 模型评估结果：{metrics}")
            
            return metrics
            
        except Exception as e:
            logger.warning(f"交叉验证失败，使用简单评估：{str(e)}")
            
            # 回退到简单评估
            predicted = self.forecast['yhat'].tail(len(actual_values)).values
            mae = mean_absolute_error(actual_values, predicted)
            mape = np.mean(np.abs((np.array(actual_values) - predicted) / np.array(actual_values))) * 100
            
            return {
                'mae': round(mae, 4),
                'mape': round(mape, 2),
                'accuracy': round((1 - mape / 100) * 100, 2)
            }


# 使用示例
if __name__ == "__main__":
    # 模拟带季节性的销售数据
    np.random.seed(42)
    dates = pd.date_range(end=pd.Timestamp.today(), periods=365, freq='D')
    trend = np.linspace(100, 200, 365)
    seasonal = 20 * np.sin(np.arange(365) * 2 * np.pi / 7)  # 周季节性
    noise = np.random.randn(365) * 10
    sales = trend + seasonal + noise
    
    # 创建并训练模型
    model = ProphetModel(
        changepoint_prior_scale=0.05,
        yearly_seasonality=True,
        weekly_seasonality=True
    )
    model.fit(sales, dates=dates)
    
    # 预测未来 30 天
    forecast = model.predict(periods=30)
    print(f"未来 30 天预测:\n{pd.DataFrame(forecast)}")
    
    # 模型评估
    metrics = model.evaluate(sales[-30:])
    print(f"模型评估：{metrics}")
