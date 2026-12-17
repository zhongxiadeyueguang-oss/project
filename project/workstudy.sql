/*
 Navicat Premium Dump SQL

 Source Server         : localhost_3306
 Source Server Type    : MySQL
 Source Server Version : 80012 (8.0.12)
 Source Host           : localhost:3306
 Source Schema         : workstudy

 Target Server Type    : MySQL
 Target Server Version : 80012 (8.0.12)
 File Encoding         : 65001

 Date: 17/12/2026 17:45:36
*/

SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

-- ----------------------------
-- Table structure for attendance
-- ----------------------------
DROP TABLE IF EXISTS `attendance`;
CREATE TABLE `attendance`  (
  `duration_minutes` int(11) NULL DEFAULT NULL,
  `application_id` bigint(20) NOT NULL,
  `check_in_time` datetime(6) NULL DEFAULT NULL,
  `check_out_time` datetime(6) NULL DEFAULT NULL,
  `employer_id` bigint(20) NOT NULL,
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `job_id` bigint(20) NOT NULL,
  `student_id` bigint(20) NOT NULL,
  `status` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL,
  `note` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL,
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_attendance_time_status`(`check_in_time` ASC, `status` ASC) USING BTREE,
  INDEX `idx_attendance_application`(`application_id` ASC) USING BTREE,
  INDEX `fk_attendance_job`(`job_id` ASC) USING BTREE,
  INDEX `fk_attendance_student`(`student_id` ASC) USING BTREE,
  INDEX `fk_attendance_employer`(`employer_id` ASC) USING BTREE,
  CONSTRAINT `fk_attendance_application` FOREIGN KEY (`application_id`) REFERENCES `job_application` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT,
  CONSTRAINT `fk_attendance_employer` FOREIGN KEY (`employer_id`) REFERENCES `sys_user` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT,
  CONSTRAINT `fk_attendance_job` FOREIGN KEY (`job_id`) REFERENCES `job` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT,
  CONSTRAINT `fk_attendance_student` FOREIGN KEY (`student_id`) REFERENCES `sys_user` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT
) ENGINE = InnoDB AUTO_INCREMENT = 12 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of attendance
-- ----------------------------
INSERT INTO `attendance` VALUES (180, 1, '2026-10-24 14:00:00.000000', '2026-10-24 17:00:00.000000', 4, 1, 1, 2, 'FINISHED', NULL);
INSERT INTO `attendance` VALUES (175, 1, '2026-10-25 14:00:00.000000', '2026-10-25 16:55:00.000000', 4, 2, 1, 2, 'FINISHED', NULL);
INSERT INTO `attendance` VALUES (175, 1, '2026-10-26 14:10:00.000000', '2026-10-26 17:05:00.000000', 4, 3, 1, 2, 'FINISHED', NULL);
INSERT INTO `attendance` VALUES (180, 1, '2026-10-27 14:00:00.000000', '2026-10-27 17:00:00.000000', 4, 4, 1, 2, 'FINISHED', NULL);
INSERT INTO `attendance` VALUES (180, 1, '2026-10-30 13:37:00.000000', '2026-10-30 16:37:00.000000', 4, 5, 1, 2, 'FINISHED', NULL);
INSERT INTO `attendance` VALUES (0, 1, '2026-10-31 23:25:19.573431', '2026-10-31 23:25:21.314652', 4, 6, 1, 2, 'ABNORMAL', '单次工时不足 30 分钟，已标记为异常');
INSERT INTO `attendance` VALUES (2, 1, '2026-11-16 09:52:38.306735', '2026-11-16 09:54:43.256553', 4, 7, 1, 2, 'ABNORMAL', '单次工时不足 30 分钟，已标记为异常');
INSERT INTO `attendance` VALUES (NULL, 8, '2026-11-16 10:13:37.032590', NULL, 4, 8, 36, 3, 'CHECKED_IN', NULL);
INSERT INTO `attendance` VALUES (3, 2, '2026-11-22 20:53:26.481836', '2026-11-22 20:56:49.495141', 4, 9, 3, 2, 'ABNORMAL', '单次工时不足 30 分钟，已标记为异常');
INSERT INTO `attendance` VALUES (3, 1, '2026-11-22 20:53:29.925401', '2026-11-22 20:56:50.703862', 4, 10, 1, 2, 'ABNORMAL', '单次工时不足 30 分钟，已标记为异常');
INSERT INTO `attendance` VALUES (3, 7, '2026-11-22 20:53:31.991108', '2026-11-22 20:56:47.872818', 4, 11, 36, 2, 'ABNORMAL', '单次工时不足 30 分钟，已标记为异常');

-- ----------------------------
-- Table structure for audit_log
-- ----------------------------
DROP TABLE IF EXISTS `audit_log`;
CREATE TABLE `audit_log`  (
  `operator_id` bigint(20) NULL DEFAULT NULL,
  `created_at` datetime(6) NULL DEFAULT NULL,
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `job_id` bigint(20) NULL DEFAULT NULL,
  `action` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL,
  `operator_name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL,
  `object_title` varchar(120) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL,
  `reason` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL,
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `fk_audit_job`(`job_id` ASC) USING BTREE,
  INDEX `fk_audit_operator`(`operator_id` ASC) USING BTREE,
  CONSTRAINT `fk_audit_job` FOREIGN KEY (`job_id`) REFERENCES `job` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT,
  CONSTRAINT `fk_audit_operator` FOREIGN KEY (`operator_id`) REFERENCES `sys_user` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT
) ENGINE = InnoDB AUTO_INCREMENT = 10 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of audit_log
-- ----------------------------
INSERT INTO `audit_log` VALUES (1, '2026-10-18 17:37:21.592288', 1, 1, 'PASS', '系统管理员', '图书整理助理', '岗位信息完整，薪资符合校内勤工助学标准');
INSERT INTO `audit_log` VALUES (1, '2026-10-19 17:37:21.592288', 2, 2, 'PASS', '系统管理员', '图书借还服务台值班员', '岗位职责清晰，工作时间合理');
INSERT INTO `audit_log` VALUES (1, '2026-10-23 17:37:21.592288', 3, 6, 'PASS', '系统管理员', '文创商店店员', '单位资质齐全，审核通过');
INSERT INTO `audit_log` VALUES (1, '2026-11-11 11:23:56.800942', 4, 12, 'PASS', '系统管理员', '文创市集新媒体运营助理', '岗位信息完整，审核通过');
INSERT INTO `audit_log` VALUES (1, '2026-11-11 11:23:57.763903', 5, 11, 'PASS', '系统管理员', '新生迎新活动现场协助', '岗位信息完整，审核通过');
INSERT INTO `audit_log` VALUES (1, '2026-11-16 10:09:14.540174', 6, 36, 'PASS', '系统管理员', '古籍修复实验室助理', '岗位信息完整，审核通过');
INSERT INTO `audit_log` VALUES (4, '2026-11-22 20:54:51.349714', 7, 36, 'SALARY_GENERATE', '张建国', '古籍修复实验室助理', '2026-11 生成 0 条结算记录');
INSERT INTO `audit_log` VALUES (4, '2026-11-23 19:43:06.680850', 8, 1, 'APPLICATION_COMPLETE', '张建国', '图书整理助理', '结束用工申请 #1');
INSERT INTO `audit_log` VALUES (2, '2026-11-23 19:43:06.788846', 9, 36, 'APPLICATION_RESIGN', '林晓雨', '古籍修复实验室助理', '学生辞职申请 #7');

-- ----------------------------
-- Table structure for employer_profile
-- ----------------------------
DROP TABLE IF EXISTS `employer_profile`;
CREATE TABLE `employer_profile`  (
  `verified` bit(1) NULL DEFAULT NULL,
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) NOT NULL,
  `phone` varchar(30) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL,
  `contact` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL,
  `company_name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL,
  `license_no` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL,
  `address` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL,
  `description` text CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL,
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `UK_b5ny604704hopfqoh2mtm0e5`(`user_id` ASC) USING BTREE,
  UNIQUE INDEX `uk_employer_license`(`license_no` ASC) USING BTREE,
  CONSTRAINT `fk_employer_user` FOREIGN KEY (`user_id`) REFERENCES `sys_user` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT
) ENGINE = InnoDB AUTO_INCREMENT = 3 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of employer_profile
-- ----------------------------
INSERT INTO `employer_profile` VALUES (b'1', 1, 4, '13900139001', '张老师', '图书馆流通部', 'XY-2024-0118', '中心图书馆一层', '负责图书馆流通服务与校内勤工助学岗位的招募管理，长期提供图书整理、读者服务等实践岗位。');
INSERT INTO `employer_profile` VALUES (b'1', 2, 5, '13900139002', '王店长', '校园文创商店', 'XY-2023-0072', '大学生活动中心一层', '校园文创商店负责文创产品设计与销售，同时运营校园咖啡角与线上商城，欢迎有创意、有责任心的同学加入。');

-- ----------------------------
-- Table structure for job
-- ----------------------------
DROP TABLE IF EXISTS `job`;
CREATE TABLE `job`  (
  `headcount` int(11) NULL DEFAULT NULL,
  `salary_amount` decimal(10, 2) NULL DEFAULT NULL,
  `urgent` bit(1) NULL DEFAULT NULL,
  `audit_time` datetime(6) NULL DEFAULT NULL,
  `created_at` datetime(6) NULL DEFAULT NULL,
  `employer_id` bigint(20) NOT NULL,
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `salary_unit` varchar(10) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL,
  `salary_type` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL,
  `status` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL,
  `category` varchar(30) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL,
  `work_time` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL,
  `location` varchar(120) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL,
  `title` varchar(120) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL,
  `description` text CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL,
  `reject_reason` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL,
  `requirements` text CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL,
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_job_employer`(`employer_id` ASC) USING BTREE,
  CONSTRAINT `fk_job_employer` FOREIGN KEY (`employer_id`) REFERENCES `sys_user` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT
) ENGINE = InnoDB AUTO_INCREMENT = 102 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of job
-- ----------------------------
INSERT INTO `job` VALUES (4, 18.00, b'1', '2026-10-18 01:37:21.592288', '2026-10-17 17:37:21.592288', 4, 1, '小时', 'HOURLY', 'PUBLISHED', '图书馆', '周一至周五 14:00-17:00', '中心图书馆二层书库', '图书整理助理', '负责图书归架、书库整理与读者咨询引导，工作环境安静，适合细心耐心的同学。', NULL, '在校本科生，每周可到岗不少于 8 小时，能长期稳定参与。');
INSERT INTO `job` VALUES (3, 16.00, b'0', '2026-10-19 01:37:21.592288', '2026-10-18 17:37:21.592288', 4, 2, '小时', 'HOURLY', 'PUBLISHED', '图书馆', '周一至周日 排班制，每次 3 小时', '中心图书馆一层服务台', '图书借还服务台值班员', '负责借还书登记、读者证办理与自助设备引导，岗前提供统一培训。', NULL, '普通话流利，有服务意识，能适应轮班。');
INSERT INTO `job` VALUES (2, 120.00, b'0', '2026-10-29 01:37:21.592288', '2026-10-28 17:37:21.592288', 4, 3, '天', 'DAILY', 'PUBLISHED', '行政', '周一至周五 09:00-16:00', '图书馆行政办公室', '馆藏档案数字化助理', '协助馆藏档案扫描、编号与电子台账录入，工作内容规范清晰。', NULL, '熟悉办公软件，打字速度较快，做事细致。');
INSERT INTO `job` VALUES (4, 100.00, b'0', '2026-10-22 01:37:21.592288', '2026-10-21 17:37:21.592288', 4, 4, '天', 'DAILY', 'PUBLISHED', '活动', '周六 09:00-17:00', '校园书店及图书馆大厅', '阅读推广活动执行志愿者', '参与读书分享会、书展的现场布置与签到引导，可积累活动执行经验。', NULL, '沟通表达良好，有活动组织经验者优先。');
INSERT INTO `job` VALUES (2, 25.00, b'0', '2026-10-23 01:37:21.592288', '2026-10-22 17:37:21.592288', 4, 5, '小时', 'HOURLY', 'PUBLISHED', '助教', '每周二、周四 19:00-21:00', '中心图书馆电子阅览室', '信息素养课程助教', '协助授课教师准备机房、答疑并统计课堂签到，适合计算机相关专业学生。', NULL, '熟悉常用检索工具与办公软件，成绩良好。');
INSERT INTO `job` VALUES (2, 15.00, b'0', '2026-10-24 01:37:21.592288', '2026-10-23 17:37:21.592288', 5, 6, '小时', 'HOURLY', 'PUBLISHED', '文创', '周末 10:00-18:00', '大学生活动中心一层', '文创商店店员', '负责店内商品陈列、收银与顾客接待，可了解文创产品的运营流程。', NULL, '形象整洁、沟通主动，有零售经验者优先。');
INSERT INTO `job` VALUES (2, 20.00, b'0', '2026-10-25 01:37:21.592288', '2026-10-24 17:37:21.592288', 5, 7, '小时', 'HOURLY', 'PUBLISHED', '文创', '每周 6 小时，时间灵活', '大学生活动中心设计工位', '文创产品设计助理', '参与校园文创产品的图案设计与打样跟进，作品可署名。', NULL, '熟悉 PS / AI 等设计软件，有作品集者优先。');
INSERT INTO `job` VALUES (3, 16.00, b'1', '2026-10-26 01:37:21.592288', '2026-10-25 17:37:21.592288', 5, 8, '小时', 'HOURLY', 'PUBLISHED', '餐饮', '工作日 12:00-14:00、17:00-19:00', '大学生活动中心咖啡角', '校园咖啡角服务员', '负责饮品制作辅助、点单收银与桌面清洁，提供岗前培训。', NULL, '身体健康，能适应站立工作，有餐饮经验优先。');
INSERT INTO `job` VALUES (1, 1200.00, b'0', '2026-10-27 01:37:21.592288', '2026-10-26 17:37:21.592288', 4, 9, '月', 'MONTHLY', 'PUBLISHED', '实验室', '每周 8 小时，时间灵活', '图书馆古籍修复实验室', '古籍修复实验室助理', '协助整理修复工具、登记实验耗材，并配合老师完成简单修复辅助工作。', NULL, '做事耐心细致，对手工与文献保护有兴趣。');
INSERT INTO `job` VALUES (1, 22.00, b'0', '2026-10-28 01:37:21.592288', '2026-10-27 17:37:21.592288', 5, 10, '小时', 'HOURLY', 'PUBLISHED', '技术', '每周 6 小时，可远程', '线上 / 大学生活动中心', '线上商城运营助理', '负责商城商品上架、图文排版与订单数据整理，可参与运营方案讨论。', NULL, '熟悉 Excel 与图片处理，有电商运营经验者优先。');
INSERT INTO `job` VALUES (5, 120.00, b'1', '2026-11-11 11:23:57.763903', '2026-10-29 17:37:21.592288', 5, 11, '天', 'DAILY', 'PUBLISHED', '活动', '迎新周 08:00-17:00', '学校南门迎新广场', '新生迎新活动现场协助', '协助迎新摊位布置、行李搬运指引与新同学咨询答疑。', NULL, '能连续到岗，吃苦耐劳，服从现场安排。');
INSERT INTO `job` VALUES (1, 20.00, b'0', '2026-11-11 11:23:56.800942', '2026-10-30 12:37:21.592288', 5, 12, '小时', 'HOURLY', 'PUBLISHED', '文创', '每周 5 小时，时间灵活', '大学生活动中心一层', '文创市集新媒体运营助理', '负责文创市集的小红书与公众号内容策划、拍摄与发布。', NULL, '有新媒体运营或摄影经验者优先，可提供作品。');
INSERT INTO `job` VALUES (2, 110.00, b'0', NULL, '2026-10-04 17:37:21.592288', 4, 13, '天', 'DAILY', 'CLOSED', '图书馆', '寒假期间 09:00-17:00', '中心图书馆各书库', '寒假图书盘点专员', '寒假期间协助完成全馆图书盘点与数据核对。', NULL, '能全程参与寒假工作，认真负责。');
INSERT INTO `job` VALUES (5, 10.00, b'0', '2026-11-16 10:09:14.540174', '2026-11-16 10:08:50.748884', 4, 36, '小时', 'HOURLY', 'PUBLISHED', '文创', '12-17', '图书馆', '古籍修复实验室助理', '安师大', NULL, '无');
INSERT INTO `job` VALUES (2, 20.00, b'0', NULL, '2026-11-20 09:00:00.000000', 4, 100, '小时', 'HOURLY', 'PENDING', '实验室', '每周 6 小时，时间灵活', '图书馆古籍修复实验室', '实验室安全巡查助理', '协助检查实验室水电与消防设施，登记巡查记录。', NULL, '做事认真，能按排班到岗。');
INSERT INTO `job` VALUES (1, 18.00, b'0', '2026-11-21 10:00:00.000000', '2026-11-20 15:00:00.000000', 4, 101, '小时', 'HOURLY', 'REJECTED', '图书馆', '周一至周五 21:00-22:30', '中心图书馆一层', '图书馆夜间值守助理', '负责闭馆前的秩序维护与设备检查。', '岗位工作时间与学校门禁规定冲突，请调整后重新提交。', '责任心强，能适应晚间工作。');

-- ----------------------------
-- Table structure for job_application
-- ----------------------------
DROP TABLE IF EXISTS `job_application`;
CREATE TABLE `job_application`  (
  `created_at` datetime(6) NULL DEFAULT NULL,
  `employer_id` bigint(20) NOT NULL,
  `handled_at` datetime(6) NULL DEFAULT NULL,
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `job_id` bigint(20) NOT NULL,
  `student_id` bigint(20) NOT NULL,
  `status` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL,
  `reply` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL,
  `cover_letter` text CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL,
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_application_job`(`job_id` ASC) USING BTREE,
  INDEX `idx_application_student`(`student_id` ASC) USING BTREE,
  INDEX `fk_application_employer`(`employer_id` ASC) USING BTREE,
  CONSTRAINT `fk_application_employer` FOREIGN KEY (`employer_id`) REFERENCES `sys_user` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT,
  CONSTRAINT `fk_application_job` FOREIGN KEY (`job_id`) REFERENCES `job` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT,
  CONSTRAINT `fk_application_student` FOREIGN KEY (`student_id`) REFERENCES `sys_user` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT
) ENGINE = InnoDB AUTO_INCREMENT = 103 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of job_application
-- ----------------------------
INSERT INTO `job_application` VALUES ('2026-10-20 17:37:21.592288', 4, '2026-11-23 19:43:06.670581', 1, 1, 2, 'COMPLETED', '用工已结束', '我是信息工程学院计算机专业学生，熟悉图书分类与上架流程，做事细致，希望利用课余时间参与图书馆整理工作。');
INSERT INTO `job_application` VALUES ('2026-10-29 17:37:21.592288', 4, '2026-11-16 09:52:14.469373', 2, 3, 2, 'HIRED', '简历初审通过，请等待录用通知', '平时经常使用办公软件整理资料，打字速度快，可以保证每周三个半天的到岗时间。');
INSERT INTO `job_application` VALUES ('2026-10-25 17:37:21.592288', 5, '2026-10-26 17:37:21.592288', 3, 6, 2, 'REJECTED', '该岗位优先考虑设计相关专业同学，感谢你的投递。', '希望在课余时间体验零售与顾客服务工作，锻炼沟通能力。');
INSERT INTO `job_application` VALUES ('2026-10-28 17:37:21.592288', 5, NULL, 4, 6, 3, 'PENDING', NULL, '我是视觉传达设计专业学生，对文创商品陈列与销售很感兴趣，周末时间充足。');
INSERT INTO `job_application` VALUES ('2026-10-26 17:37:21.592288', 5, '2026-10-27 17:37:21.592288', 5, 7, 3, 'APPROVED', '简历初审通过，等待录用通知。', '有插画与平面设计经验，可提供作品集，希望参与校园文创产品设计。');
INSERT INTO `job_application` VALUES ('2026-11-11 11:25:22.466937', 4, NULL, 6, 9, 2, 'PENDING', NULL, '123\n联系电话：13800138001');
INSERT INTO `job_application` VALUES ('2026-11-16 10:09:31.054082', 4, '2026-11-23 19:43:06.776082', 7, 36, 2, 'RESIGNED', '学生已辞职', '无\n联系电话：13800138001');
INSERT INTO `job_application` VALUES ('2026-11-16 10:11:12.223219', 4, '2026-11-16 10:11:53.558466', 8, 36, 3, 'HIRED', '简历初审通过，请等待录用通知', '无\n联系电话：13800138002');
INSERT INTO `job_application` VALUES ('2026-11-18 10:00:00.000000', 4, '2026-11-19 09:00:00.000000', 100, 2, 2, 'WITHDRAWN', '学生主动撤回申请', '希望参与图书馆服务台值班，锻炼沟通能力。');
INSERT INTO `job_application` VALUES ('2026-09-01 09:00:00.000000', 4, '2026-11-20 18:00:00.000000', 101, 4, 2, 'COMPLETED', '用工已结束', '希望参与阅读推广活动的现场执行。');
INSERT INTO `job_application` VALUES ('2026-09-05 09:00:00.000000', 4, '2026-11-18 16:00:00.000000', 102, 5, 3, 'RESIGNED', '学生已辞职', '对信息素养课程助教岗位感兴趣。');

-- ----------------------------
-- Table structure for message
-- ----------------------------
DROP TABLE IF EXISTS `message`;
CREATE TABLE `message`  (
  `read_flag` bit(1) NOT NULL,
  `created_at` datetime(6) NULL DEFAULT NULL,
  `sender_id` bigint(20) NULL DEFAULT NULL,
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `receiver_id` bigint(20) NOT NULL,
  `type` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL,
  `title` varchar(150) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL,
  `content` varchar(2000) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL,
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `fk_message_from`(`sender_id` ASC) USING BTREE,
  INDEX `fk_message_to`(`receiver_id` ASC) USING BTREE,
  CONSTRAINT `fk_message_from` FOREIGN KEY (`sender_id`) REFERENCES `sys_user` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT,
  CONSTRAINT `fk_message_to` FOREIGN KEY (`receiver_id`) REFERENCES `sys_user` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT
) ENGINE = InnoDB AUTO_INCREMENT = 124 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of message
-- ----------------------------
INSERT INTO `message` VALUES (b'1', '2026-10-21 17:37:21.000000', 4, 1, 2, 'APPLICATION', '录用通知', '恭喜！你已被《图书整理助理》录用，请按排班表于周一 14:00 到中心图书馆二层书库报到。');
INSERT INTO `message` VALUES (b'1', '2026-10-22 17:37:21.000000', 4, 2, 2, 'SALARY', '薪资发放通知', '你在岗位《图书整理助理》的 2026-09 薪资 549.00 元已发放，请查收。');
INSERT INTO `message` VALUES (b'1', '2026-10-26 17:37:21.000000', 4, 3, 2, 'APPLICATION', '申请结果通知', '你申请的岗位《文创商店店员》未通过：该岗位优先考虑设计相关专业同学，感谢你的投递。');
INSERT INTO `message` VALUES (b'1', '2026-10-23 17:37:21.000000', 1, 4, 2, 'SYSTEM', '公告：关于2026年秋季学期勤工助学岗位申报的通知', '各用人单位即日起可在平台发布2026年秋季学期勤工助学岗位，岗位经管理员审核通过后上架。');
INSERT INTO `message` VALUES (b'1', '2026-10-29 10:00:00.000000', 4, 5, 2, 'SALARY', '薪资到账提醒', '你在岗位《图书整理助理》的 2026-10 薪资 540.00 元已发放，请注意查收。');
INSERT INTO `message` VALUES (b'1', '2026-10-28 09:12:00.000000', 4, 6, 2, 'APPLICATION', '排班调整通知', '本周四下午的图书整理班次调整到 15:00-17:00，请留意打卡时间。');
INSERT INTO `message` VALUES (b'1', '2026-10-27 18:20:00.000000', 4, 7, 2, 'AUDIT', '考勤提醒', '你 10 月 26 日的考勤记录已确认，工时 2 小时 55 分钟。');
INSERT INTO `message` VALUES (b'1', '2026-10-26 08:30:00.000000', 1, 8, 2, 'SYSTEM', '岗位推荐', '根据你的专业，为你推荐《校园新媒体运营助理》，可在岗位大厅查看。');
INSERT INTO `message` VALUES (b'1', '2026-10-25 20:00:00.000000', 1, 9, 2, 'SYSTEM', '评价邀请', '你已完成《图书整理助理》岗位，欢迎对雇主进行评价。');
INSERT INTO `message` VALUES (b'1', '2026-10-24 21:10:00.000000', 1, 10, 2, 'SYSTEM', '账号安全提醒', '你的账号已在新设备登录，如非本人操作请及时修改密码。');
INSERT INTO `message` VALUES (b'1', '2026-10-29 11:00:00.000000', 5, 11, 3, 'APPLICATION', '申请已受理', '你申请的《文创商店店员》已受理，请等待雇主审核。');
INSERT INTO `message` VALUES (b'0', '2026-10-28 14:00:00.000000', 5, 12, 3, 'APPLICATION', '面试通知', '请于 10 月 30 日 15:00 到文创商店参加面试。');
INSERT INTO `message` VALUES (b'1', '2026-10-27 16:00:00.000000', 5, 13, 3, 'APPLICATION', '申请未通过', '你申请的《活动摄影助理》未通过，可继续关注其他岗位。');
INSERT INTO `message` VALUES (b'0', '2026-10-26 10:00:00.000000', 5, 14, 3, 'SALARY', '薪资发放通知', '你的 2026-09 薪资 320.00 元已发放，请查收。');
INSERT INTO `message` VALUES (b'0', '2026-10-24 09:00:00.000000', 1, 15, 3, 'SYSTEM', '实名认证提醒', '完成实名认证后可申请更多校内岗位。');
INSERT INTO `message` VALUES (b'1', '2026-10-20 10:00:00.000000', 1, 16, 3, 'SYSTEM', '公告：勤工俭学安全须知', '校外岗位请注意人身与财产安全，遇到问题及时联系学校。');
INSERT INTO `message` VALUES (b'0', '2026-10-29 09:30:00.000000', 2, 17, 4, 'APPLICATION', '新的岗位申请', '林晓雨申请了你的《图书整理助理》岗位，请及时处理。');
INSERT INTO `message` VALUES (b'0', '2026-10-28 17:00:00.000000', 3, 18, 4, 'APPLICATION', '新的岗位申请', '陈子昂申请了你的《前台接待助理》岗位，请及时处理。');
INSERT INTO `message` VALUES (b'1', '2026-10-22 14:00:00.000000', 1, 19, 4, 'SYSTEM', '岗位审核通过', '你发布的《图书整理助理》已通过审核并上架。');
INSERT INTO `message` VALUES (b'0', '2026-10-30 08:00:00.000000', 1, 20, 4, 'SALARY', '结算提醒', '10 月薪资账单可生成了，请及时核对。');
INSERT INTO `message` VALUES (b'1', '2026-10-26 10:00:00.000000', 1, 21, 4, 'SYSTEM', '评价提醒', '学生已完成评价，请查看评价详情。');
INSERT INTO `message` VALUES (b'1', '2026-10-24 22:00:00.000000', 1, 22, 4, 'SYSTEM', '账号安全提醒', '你的账号已在新设备登录，如非本人操作请及时修改密码。');
INSERT INTO `message` VALUES (b'0', '2026-10-29 15:30:00.000000', 3, 23, 5, 'APPLICATION', '新的岗位申请', '陈子昂申请了你的《文创商店店员》岗位，请及时处理。');
INSERT INTO `message` VALUES (b'0', '2026-10-27 11:00:00.000000', 1, 24, 5, 'SYSTEM', '岗位审核未通过', '你发布的《活动摄影助理》未通过，原因：安全说明不完整。');
INSERT INTO `message` VALUES (b'0', '2026-10-30 08:30:00.000000', 1, 25, 5, 'SALARY', '结算提醒', '本月薪资账单尚未确认发放，请及时处理。');
INSERT INTO `message` VALUES (b'1', '2026-10-25 10:00:00.000000', 1, 26, 5, 'SYSTEM', '评价提醒', '收到新的雇主评价，请查看。');
INSERT INTO `message` VALUES (b'1', '2026-10-20 09:00:00.000000', 1, 27, 5, 'SYSTEM', '公告：2026 秋季岗位申报', '请于 11 月 5 日前完成岗位申报。');
INSERT INTO `message` VALUES (b'1', '2026-10-18 20:00:00.000000', 1, 28, 5, 'SYSTEM', '账号安全提醒', '请妥善保管账号密码，勿向他人透露。');
INSERT INTO `message` VALUES (b'1', '2026-10-30 08:00:00.000000', 4, 29, 1, 'AUDIT', '待审核岗位提醒', '有 2 个新岗位等待审核，请及时处理。');
INSERT INTO `message` VALUES (b'1', '2026-10-29 18:00:00.000000', 5, 30, 1, 'AUDIT', '用户注册提醒', '新注册雇主 1 个，请关注资质审核。');
INSERT INTO `message` VALUES (b'1', '2026-10-28 07:00:00.000000', NULL, 31, 1, 'SYSTEM', '系统巡检完成', '平台日常巡检完成，无异常。');
INSERT INTO `message` VALUES (b'1', '2026-10-27 03:00:00.000000', NULL, 32, 1, 'SYSTEM', '数据备份完成', '今日数据备份已完成。');
INSERT INTO `message` VALUES (b'1', '2026-10-26 18:00:00.000000', NULL, 33, 1, 'AUDIT', '审核统计', '本周共审核岗位 3 个，全部处理完毕。');
INSERT INTO `message` VALUES (b'1', '2026-10-23 10:00:00.000000', NULL, 34, 1, 'SYSTEM', '公告发布成功', '你发布的《关于2026年秋季学期勤工助学岗位申报的通知》已生效。');
INSERT INTO `message` VALUES (b'0', '2026-11-11 11:23:56.834467', 1, 115, 5, 'AUDIT', '岗位审核结果通知', '你发布的岗位《文创市集新媒体运营助理》已通过审核并上架。');
INSERT INTO `message` VALUES (b'0', '2026-11-11 11:23:57.763903', 1, 116, 5, 'AUDIT', '岗位审核结果通知', '你发布的岗位《新生迎新活动现场协助》已通过审核并上架。');
INSERT INTO `message` VALUES (b'0', '2026-11-16 09:52:14.469373', 4, 117, 2, 'APPLICATION', '录用通知', '恭喜！你已被《馆藏档案数字化助理》录用，请按时打卡并完成工作。');
INSERT INTO `message` VALUES (b'0', '2026-11-16 10:07:21.095023', 4, 118, 2, 'SALARY', '薪资发放通知', '你在岗位《图书整理助理》的 2026-10 薪资 270.00 元已发放，请查收。');
INSERT INTO `message` VALUES (b'0', '2026-11-16 10:09:14.543060', 1, 119, 4, 'AUDIT', '岗位审核结果通知', '你发布的岗位《古籍修复实验室助理》已通过审核并上架。');
INSERT INTO `message` VALUES (b'0', '2026-11-16 10:11:53.560473', 4, 120, 3, 'APPLICATION', '录用通知', '恭喜！你已被《古籍修复实验室助理》录用，请按时打卡并完成工作。');
INSERT INTO `message` VALUES (b'0', '2026-11-16 10:11:55.693406', 4, 121, 2, 'APPLICATION', '录用通知', '恭喜！你已被《古籍修复实验室助理》录用，请按时打卡并完成工作。');
INSERT INTO `message` VALUES (b'0', '2026-11-23 19:43:06.713748', 4, 122, 2, 'APPLICATION', '用工结束通知', '你在《图书整理助理》的用工已结束，可对岗位及负责人进行评价。');
INSERT INTO `message` VALUES (b'0', '2026-11-23 19:43:06.788846', 2, 123, 4, 'APPLICATION', '学生辞职通知', '学生已辞去《古籍修复实验室助理》岗位，请及时处理后续考勤与结算。');

-- ----------------------------
-- Table structure for notice
-- ----------------------------
DROP TABLE IF EXISTS `notice`;
CREATE TABLE `notice`  (
  `created_at` datetime(6) NULL DEFAULT NULL,
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `publisher_id` bigint(20) NULL DEFAULT NULL,
  `type` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL,
  `publisher_name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL,
  `title` varchar(150) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL,
  `content` text CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL,
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `fk_notice_publisher`(`publisher_id` ASC) USING BTREE,
  CONSTRAINT `fk_notice_publisher` FOREIGN KEY (`publisher_id`) REFERENCES `sys_user` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT
) ENGINE = InnoDB AUTO_INCREMENT = 26 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of notice
-- ----------------------------
INSERT INTO `notice` VALUES ('2026-10-23 17:37:21.592288', 1, 1, 'ANNOUNCEMENT', '系统管理员', '关于2026年秋季学期勤工助学岗位申报的通知', '各用人单位即日起可在平台发布2026年秋季学期勤工助学岗位，岗位经管理员审核通过后自动上架。请各单位如实填写岗位职责、工作时间与薪资标准，并于10月31日前完成申报。');
INSERT INTO `notice` VALUES ('2026-10-26 17:37:21.592288', 2, 1, 'SYSTEM', '系统管理员', '勤工助学考勤打卡与工时结算说明', '学生到岗后需在平台完成签到与签退，单次工时不足30分钟将标记为异常。每月末由用人单位按打卡时长生成薪资记录，审核确认后发放。如遇打卡异常，请及时联系用人部门。');
INSERT INTO `notice` VALUES ('2026-10-29 17:37:21.592288', 3, 1, 'ANNOUNCEMENT', '系统管理员', '校园勤工岗位安全提示', '请同学们通过平台正规渠道申请岗位，不向任何单位或个人缴纳押金、培训费。工作中注意人身与财产安全，遇到问题可拨打学生资助管理中心电话 0571-8888 1234 咨询。');

-- ----------------------------
-- Table structure for review
-- ----------------------------
DROP TABLE IF EXISTS `review`;
CREATE TABLE `review`  (
  `rating` int(11) NULL DEFAULT NULL,
  `application_id` bigint(20) NOT NULL,
  `created_at` datetime(6) NULL DEFAULT NULL,
  `reviewer_id` bigint(20) NOT NULL,
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `job_id` bigint(20) NOT NULL,
  `reviewee_id` bigint(20) NOT NULL,
  `reviewer_role` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL,
  `content` text CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL,
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `fk_review_application`(`application_id` ASC) USING BTREE,
  INDEX `fk_review_job`(`job_id` ASC) USING BTREE,
  INDEX `fk_review_from`(`reviewer_id` ASC) USING BTREE,
  INDEX `fk_review_to`(`reviewee_id` ASC) USING BTREE,
  CONSTRAINT `fk_review_application` FOREIGN KEY (`application_id`) REFERENCES `job_application` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT,
  CONSTRAINT `fk_review_from` FOREIGN KEY (`reviewer_id`) REFERENCES `sys_user` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT,
  CONSTRAINT `fk_review_job` FOREIGN KEY (`job_id`) REFERENCES `job` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT,
  CONSTRAINT `fk_review_to` FOREIGN KEY (`reviewee_id`) REFERENCES `sys_user` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT
) ENGINE = InnoDB AUTO_INCREMENT = 3 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of review
-- ----------------------------
INSERT INTO `review` VALUES (5, 1, '2026-10-28 17:37:21.592288', 2, 1, 1, 4, 'STUDENT', '工作安排清晰，老师很耐心，图书整理流程也很规范，收获很大。');
INSERT INTO `review` VALUES (5, 1, '2026-10-29 17:37:21.592288', 4, 2, 1, 2, 'EMPLOYER', '林晓雨同学到岗准时、细致负责，整理效率高，是位可靠的勤工伙伴。');

-- ----------------------------
-- Table structure for salary_record
-- ----------------------------
DROP TABLE IF EXISTS `salary_record`;
CREATE TABLE `salary_record`  (
  `amount` decimal(10, 2) NULL DEFAULT NULL,
  `hours` decimal(8, 1) NULL DEFAULT NULL,
  `rate` decimal(10, 2) NULL DEFAULT NULL,
  `period` varchar(7) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL,
  `application_id` bigint(20) NOT NULL,
  `created_at` datetime(6) NULL DEFAULT NULL,
  `employer_id` bigint(20) NOT NULL,
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `job_id` bigint(20) NOT NULL,
  `paid_at` datetime(6) NULL DEFAULT NULL,
  `student_id` bigint(20) NOT NULL,
  `status` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL,
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_salary_employer_period`(`employer_id` ASC, `period` ASC) USING BTREE,
  INDEX `fk_salary_application`(`application_id` ASC) USING BTREE,
  INDEX `fk_salary_job`(`job_id` ASC) USING BTREE,
  INDEX `fk_salary_student`(`student_id` ASC) USING BTREE,
  CONSTRAINT `fk_salary_application` FOREIGN KEY (`application_id`) REFERENCES `job_application` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT,
  CONSTRAINT `fk_salary_employer` FOREIGN KEY (`employer_id`) REFERENCES `sys_user` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT,
  CONSTRAINT `fk_salary_job` FOREIGN KEY (`job_id`) REFERENCES `job` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT,
  CONSTRAINT `fk_salary_student` FOREIGN KEY (`student_id`) REFERENCES `sys_user` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT
) ENGINE = InnoDB AUTO_INCREMENT = 101 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of salary_record
-- ----------------------------
INSERT INTO `salary_record` VALUES (549.00, 30.5, 18.00, '2026-09', 1, '2026-10-21 17:37:21.592288', 4, 1, 1, '2026-10-22 17:37:21.592288', 2, 'PAID');
INSERT INTO `salary_record` VALUES (270.00, 15.0, 18.00, '2026-10', 1, '2026-10-29 17:37:21.592288', 4, 2, 1, '2026-11-16 10:07:21.093504', 2, 'PAID');
INSERT INTO `salary_record` VALUES (200.00, 10.0, 20.00, '2026-11', 101, '2026-11-20 19:00:00.000000', 4, 100, 4, NULL, 2, 'PENDING');

-- ----------------------------
-- Table structure for student_profile
-- ----------------------------
DROP TABLE IF EXISTS `student_profile`;
CREATE TABLE `student_profile`  (
  `verified` bit(1) NULL DEFAULT NULL,
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) NOT NULL,
  `grade` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL,
  `id_card_masked` varchar(30) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL,
  `student_no` varchar(30) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL,
  `college` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL,
  `major` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL,
  `skills` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL,
  `bio` text CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL,
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `UK_99mm2qc8gq78mojsjmdhqqrtd`(`user_id` ASC) USING BTREE,
  UNIQUE INDEX `uk_student_no`(`student_no` ASC) USING BTREE,
  UNIQUE INDEX `uk_student_id_card`(`id_card_masked` ASC) USING BTREE,
  CONSTRAINT `fk_student_user` FOREIGN KEY (`user_id`) REFERENCES `sys_user` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT
) ENGINE = InnoDB AUTO_INCREMENT = 4 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of student_profile
-- ----------------------------
INSERT INTO `student_profile` VALUES (b'1', 1, 2, '2022级', '3301********0327', '2022010301', '信息工程学院', '计算机科学与技术', 'Java,Python,文档整理,java', '性格踏实，有图书馆志愿服务经历，课余时间充裕。');
INSERT INTO `student_profile` VALUES (b'1', 2, 3, '2023级', '6958********4584', '2023010215', '艺术设计学院', '视觉传达设计', 'Photoshop,Illustrator,插画设计', '喜欢设计与摄影，希望参与文创相关的勤工岗位。');

-- ----------------------------
-- Table structure for sys_user
-- ----------------------------
DROP TABLE IF EXISTS `sys_user`;
CREATE TABLE `sys_user`  (
  `credit_score` int(11) NULL DEFAULT NULL,
  `status` int(11) NOT NULL,
  `created_at` datetime(6) NULL DEFAULT NULL,
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `role` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL,
  `phone` varchar(30) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL,
  `real_name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL,
  `username` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL,
  `password` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL,
  `avatar` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL,
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_user_username`(`username` ASC) USING BTREE,
  UNIQUE INDEX `uk_user_phone`(`phone` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 7 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of sys_user
-- ----------------------------
INSERT INTO `sys_user` VALUES (100, 1, '2026-09-30 17:37:21.592288', 1, 'ADMIN', '13700137000', '系统管理员', 'admin', 'admin123', NULL);
INSERT INTO `sys_user` VALUES (98, 1, '2026-10-10 17:37:21.592288', 2, 'STUDENT', '13800138001', '林晓雨', 'student1', '123456', NULL);
INSERT INTO `sys_user` VALUES (100, 1, '2026-10-15 17:37:21.592288', 3, 'STUDENT', '13800138002', '陈子昂', 'student2', '123456', NULL);
INSERT INTO `sys_user` VALUES (100, 1, '2026-10-05 17:37:21.592288', 4, 'EMPLOYER', '13900139001', '张建国', 'employer1', '123456', NULL);
INSERT INTO `sys_user` VALUES (100, 1, '2026-10-12 17:37:21.592288', 5, 'EMPLOYER', '13900139002', '王敏', 'employer2', '123456', NULL);

SET FOREIGN_KEY_CHECKS = 1;
