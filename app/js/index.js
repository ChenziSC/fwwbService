import React from 'react';
import ReactDOM from 'react-dom';
import '../css/custom.css';
import App from '../components/app.jsx';
import { ConfigProvider } from 'antd';
import zhCN from 'antd/es/locale/zh_CN';

ReactDOM.render(
    <ConfigProvider locale={zhCN}>
        <App />
    </ConfigProvider>
    , document.getElementById('root'));