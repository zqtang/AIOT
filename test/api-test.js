const axios = require('axios');

const BASE_URL = 'http://localhost:8080/api';

const testCases = [
  {
    name: '测试设备管理API',
    tests: [
      {
        name: '获取设备列表',
        method: 'GET',
        path: '/device',
        expectedStatus: 200
      },
      {
        name: '创建设备',
        method: 'POST',
        path: '/device',
        body: {
          deviceName: '测试设备',
          deviceCode: 'TEST-001',
          deviceType: 'SENSOR',
          protocolType: 'MQTT',
          status: 'ONLINE',
          tenantId: 1
        },
        expectedStatus: 200
      }
    ]
  },
  {
    name: '测试用户管理API',
    tests: [
      {
        name: '获取用户列表',
        method: 'GET',
        path: '/user',
        expectedStatus: 200
      }
    ]
  },
  {
    name: '测试遥测数据API',
    tests: [
      {
        name: '查询遥测数据',
        method: 'GET',
        path: '/data/telemetry?deviceId=1&startTime=2024-01-01T00:00:00&endTime=2024-01-31T23:59:59',
        expectedStatus: 200
      }
    ]
  },
  {
    name: '测试规则引擎API',
    tests: [
      {
        name: '获取规则链列表',
        method: 'GET',
        path: '/rule/chain',
        expectedStatus: 200
      }
    ]
  },
  {
    name: '测试告警管理API',
    tests: [
      {
        name: '获取告警列表',
        method: 'GET',
        path: '/alarm',
        expectedStatus: 200
      }
    ]
  },
  {
    name: '测试AI分析API',
    tests: [
      {
        name: '获取异常检测统计',
        method: 'GET',
        path: '/ai/anomaly/statistics',
        expectedStatus: 200
      },
      {
        name: '获取预测模型列表',
        method: 'GET',
        path: '/ai/prediction/models',
        expectedStatus: 200
      }
    ]
  },
  {
    name: '测试边缘协同API',
    tests: [
      {
        name: '获取边缘节点列表',
        method: 'GET',
        path: '/edge/nodes',
        expectedStatus: 200
      }
    ]
  }
];

async function runTests() {
  console.log('========================================');
  console.log('API自动化测试套件');
  console.log('========================================\n');

  let passed = 0;
  let failed = 0;

  for (const suite of testCases) {
    console.log(`\n【测试套件】${suite.name}`);
    console.log('------------------------');

    for (const test of suite.tests) {
      try {
        const url = `${BASE_URL}${test.path}`;
        console.log(`\n测试: ${test.name}`);
        console.log(`请求: ${test.method} ${url}`);

        let response;
        if (test.method === 'GET') {
          response = await axios.get(url);
        } else if (test.method === 'POST') {
          response = await axios.post(url, test.body);
        } else if (test.method === 'PUT') {
          response = await axios.put(url, test.body);
        } else if (test.method === 'DELETE') {
          response = await axios.delete(url);
        }

        if (response.status === test.expectedStatus) {
          console.log(`✓ 状态码: ${response.status} - 通过`);
          passed++;
        } else {
          console.log(`✗ 状态码: ${response.status} (预期: ${test.expectedStatus}) - 失败`);
          failed++;
        }
      } catch (error) {
        console.log(`✗ 错误: ${error.message} - 失败`);
        failed++;
      }
    }
  }

  console.log('\n========================================');
  console.log('测试结果汇总');
  console.log('========================================');
  console.log(`通过: ${passed}`);
  console.log(`失败: ${failed}`);
  console.log(`总计: ${passed + failed}`);
  console.log(`成功率: ${((passed / (passed + failed)) * 100).toFixed(1)}%`);
}

runTests().catch(console.error);