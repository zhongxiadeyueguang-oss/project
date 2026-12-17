-- =============================================================
--  勤工云 · 高校勤工俭学平台 数据库初始化脚本
--  数据库：workstudy      引擎：MySQL 8.0+
--  字符集：utf8mb4        排序规则：utf8mb4_general_ci
--  执行方式：mysql -uroot -p < workstudy.sql
--  说明：脚本可重复执行（建表使用 IF NOT EXISTS，数据使用 INSERT IGNORE）
-- =============================================================

SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

CREATE DATABASE IF NOT EXISTS `workstudy` DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
USE `workstudy`;

-- -------------------------------------------------------------
--  表结构定义
-- -------------------------------------------------------------

/*!40101 SET @OLD_CHARACTER_SET_CLIENT=@@CHARACTER_SET_CLIENT */;
/*!40101 SET @OLD_CHARACTER_SET_RESULTS=@@CHARACTER_SET_RESULTS */;
/*!40101 SET @OLD_COLLATION_CONNECTION=@@COLLATION_CONNECTION */;
 SET NAMES utf8mb4 ;
/*!40103 SET @OLD_TIME_ZONE=@@TIME_ZONE */;
/*!40103 SET TIME_ZONE='+00:00' */;
/*!40014 SET @OLD_UNIQUE_CHECKS=@@UNIQUE_CHECKS, UNIQUE_CHECKS=0 */;
/*!40014 SET @OLD_FOREIGN_KEY_CHECKS=@@FOREIGN_KEY_CHECKS, FOREIGN_KEY_CHECKS=0 */;
/*!40101 SET @OLD_SQL_MODE=@@SQL_MODE, SQL_MODE='NO_AUTO_VALUE_ON_ZERO' */;
/*!40111 SET @OLD_SQL_NOTES=@@SQL_NOTES, SQL_NOTES=0 */;

/*!40101 SET @saved_cs_client     = @@character_set_client */;
 SET character_set_client = utf8mb4 ;
CREATE TABLE IF NOT EXISTS `attendance` (
  `duration_minutes` int(11) DEFAULT NULL,
  `application_id` bigint(20) NOT NULL,
  `check_in_time` datetime(6) DEFAULT NULL,
  `check_out_time` datetime(6) DEFAULT NULL,
  `employer_id` bigint(20) NOT NULL,
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `job_id` bigint(20) NOT NULL,
  `student_id` bigint(20) NOT NULL,
  `status` varchar(20) COLLATE utf8mb4_general_ci NOT NULL,
  `note` varchar(255) COLLATE utf8mb4_general_ci DEFAULT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=6 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

/*!40101 SET @saved_cs_client     = @@character_set_client */;
 SET character_set_client = utf8mb4 ;
CREATE TABLE IF NOT EXISTS `audit_log` (
  `operator_id` bigint(20) DEFAULT NULL,
  `created_at` datetime(6) DEFAULT NULL,
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `job_id` bigint(20) DEFAULT NULL,
  `action` varchar(20) COLLATE utf8mb4_general_ci DEFAULT NULL,
  `operator_name` varchar(50) COLLATE utf8mb4_general_ci DEFAULT NULL,
  `object_title` varchar(120) COLLATE utf8mb4_general_ci DEFAULT NULL,
  `reason` varchar(255) COLLATE utf8mb4_general_ci DEFAULT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=4 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

/*!40101 SET @saved_cs_client     = @@character_set_client */;
 SET character_set_client = utf8mb4 ;
CREATE TABLE IF NOT EXISTS `employer_profile` (
  `verified` bit(1) DEFAULT NULL,
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) NOT NULL,
  `phone` varchar(30) COLLATE utf8mb4_general_ci DEFAULT NULL,
  `contact` varchar(50) COLLATE utf8mb4_general_ci DEFAULT NULL,
  `company_name` varchar(100) COLLATE utf8mb4_general_ci DEFAULT NULL,
  `license_no` varchar(100) COLLATE utf8mb4_general_ci DEFAULT NULL,
  `address` varchar(200) COLLATE utf8mb4_general_ci DEFAULT NULL,
  `description` text COLLATE utf8mb4_general_ci,
  PRIMARY KEY (`id`),
  UNIQUE KEY `UK_b5ny604704hopfqoh2mtm0e5` (`user_id`)
) ENGINE=InnoDB AUTO_INCREMENT=3 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

/*!40101 SET @saved_cs_client     = @@character_set_client */;
 SET character_set_client = utf8mb4 ;
CREATE TABLE IF NOT EXISTS `job` (
  `headcount` int(11) DEFAULT NULL,
  `salary_amount` decimal(10,2) DEFAULT NULL,
  `urgent` bit(1) DEFAULT NULL,
  `audit_time` datetime(6) DEFAULT NULL,
  `created_at` datetime(6) DEFAULT NULL,
  `employer_id` bigint(20) NOT NULL,
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `salary_unit` varchar(10) COLLATE utf8mb4_general_ci DEFAULT NULL,
  `salary_type` varchar(20) COLLATE utf8mb4_general_ci DEFAULT NULL,
  `status` varchar(20) COLLATE utf8mb4_general_ci NOT NULL,
  `category` varchar(30) COLLATE utf8mb4_general_ci DEFAULT NULL,
  `work_time` varchar(100) COLLATE utf8mb4_general_ci DEFAULT NULL,
  `location` varchar(120) COLLATE utf8mb4_general_ci DEFAULT NULL,
  `title` varchar(120) COLLATE utf8mb4_general_ci NOT NULL,
  `description` text COLLATE utf8mb4_general_ci,
  `reject_reason` varchar(255) COLLATE utf8mb4_general_ci DEFAULT NULL,
  `requirements` text COLLATE utf8mb4_general_ci,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=20 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

/*!40101 SET @saved_cs_client     = @@character_set_client */;
 SET character_set_client = utf8mb4 ;
CREATE TABLE IF NOT EXISTS `job_application` (
  `created_at` datetime(6) DEFAULT NULL,
  `employer_id` bigint(20) NOT NULL,
  `handled_at` datetime(6) DEFAULT NULL,
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `job_id` bigint(20) NOT NULL,
  `student_id` bigint(20) NOT NULL,
  `status` varchar(20) COLLATE utf8mb4_general_ci NOT NULL,
  `reply` varchar(500) COLLATE utf8mb4_general_ci DEFAULT NULL,
  `cover_letter` text COLLATE utf8mb4_general_ci,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=6 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

/*!40101 SET @saved_cs_client     = @@character_set_client */;
 SET character_set_client = utf8mb4 ;
CREATE TABLE IF NOT EXISTS `message` (
  `read_flag` bit(1) NOT NULL,
  `created_at` datetime(6) DEFAULT NULL,
  `sender_id` bigint(20) DEFAULT NULL,
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `receiver_id` bigint(20) NOT NULL,
  `type` varchar(20) COLLATE utf8mb4_general_ci DEFAULT NULL,
  `title` varchar(150) COLLATE utf8mb4_general_ci DEFAULT NULL,
  `content` varchar(2000) COLLATE utf8mb4_general_ci DEFAULT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=35 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

/*!40101 SET @saved_cs_client     = @@character_set_client */;
 SET character_set_client = utf8mb4 ;
CREATE TABLE IF NOT EXISTS `notice` (
  `created_at` datetime(6) DEFAULT NULL,
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `publisher_id` bigint(20) DEFAULT NULL,
  `type` varchar(20) COLLATE utf8mb4_general_ci DEFAULT NULL,
  `publisher_name` varchar(50) COLLATE utf8mb4_general_ci DEFAULT NULL,
  `title` varchar(150) COLLATE utf8mb4_general_ci NOT NULL,
  `content` text COLLATE utf8mb4_general_ci,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=10 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

/*!40101 SET @saved_cs_client     = @@character_set_client */;
 SET character_set_client = utf8mb4 ;
CREATE TABLE IF NOT EXISTS `review` (
  `rating` int(11) DEFAULT NULL,
  `application_id` bigint(20) NOT NULL,
  `created_at` datetime(6) DEFAULT NULL,
  `reviewer_id` bigint(20) NOT NULL,
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `job_id` bigint(20) NOT NULL,
  `reviewee_id` bigint(20) NOT NULL,
  `reviewer_role` varchar(20) COLLATE utf8mb4_general_ci DEFAULT NULL,
  `content` text COLLATE utf8mb4_general_ci,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=3 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

/*!40101 SET @saved_cs_client     = @@character_set_client */;
 SET character_set_client = utf8mb4 ;
CREATE TABLE IF NOT EXISTS `salary_record` (
  `amount` decimal(10,2) DEFAULT NULL,
  `hours` decimal(8,1) DEFAULT NULL,
  `rate` decimal(10,2) DEFAULT NULL,
  `period` varchar(7) COLLATE utf8mb4_general_ci DEFAULT NULL,
  `application_id` bigint(20) NOT NULL,
  `created_at` datetime(6) DEFAULT NULL,
  `employer_id` bigint(20) NOT NULL,
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `job_id` bigint(20) NOT NULL,
  `paid_at` datetime(6) DEFAULT NULL,
  `student_id` bigint(20) NOT NULL,
  `status` varchar(20) COLLATE utf8mb4_general_ci NOT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=3 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

/*!40101 SET @saved_cs_client     = @@character_set_client */;
 SET character_set_client = utf8mb4 ;
CREATE TABLE IF NOT EXISTS `student_profile` (
  `verified` bit(1) DEFAULT NULL,
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) NOT NULL,
  `grade` varchar(20) COLLATE utf8mb4_general_ci DEFAULT NULL,
  `id_card_masked` varchar(30) COLLATE utf8mb4_general_ci DEFAULT NULL,
  `student_no` varchar(30) COLLATE utf8mb4_general_ci DEFAULT NULL,
  `college` varchar(50) COLLATE utf8mb4_general_ci DEFAULT NULL,
  `major` varchar(50) COLLATE utf8mb4_general_ci DEFAULT NULL,
  `skills` varchar(500) COLLATE utf8mb4_general_ci DEFAULT NULL,
  `bio` text COLLATE utf8mb4_general_ci,
  PRIMARY KEY (`id`),
  UNIQUE KEY `UK_99mm2qc8gq78mojsjmdhqqrtd` (`user_id`)
) ENGINE=InnoDB AUTO_INCREMENT=3 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

/*!40101 SET @saved_cs_client     = @@character_set_client */;
 SET character_set_client = utf8mb4 ;
CREATE TABLE IF NOT EXISTS `sys_user` (
  `credit_score` int(11) DEFAULT NULL,
  `status` int(11) NOT NULL,
  `created_at` datetime(6) DEFAULT NULL,
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `role` varchar(20) COLLATE utf8mb4_general_ci NOT NULL,
  `phone` varchar(30) COLLATE utf8mb4_general_ci DEFAULT NULL,
  `real_name` varchar(50) COLLATE utf8mb4_general_ci DEFAULT NULL,
  `username` varchar(50) COLLATE utf8mb4_general_ci NOT NULL,
  `password` varchar(100) COLLATE utf8mb4_general_ci NOT NULL,
  `avatar` varchar(255) COLLATE utf8mb4_general_ci DEFAULT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_user_username` (`username`)
) ENGINE=InnoDB AUTO_INCREMENT=6 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;
/*!40101 SET character_set_client = @saved_cs_client */;
/*!40103 SET TIME_ZONE=@OLD_TIME_ZONE */;

/*!40101 SET SQL_MODE=@OLD_SQL_MODE */;
/*!40014 SET FOREIGN_KEY_CHECKS=@OLD_FOREIGN_KEY_CHECKS */;
/*!40014 SET UNIQUE_CHECKS=@OLD_UNIQUE_CHECKS */;
/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
/*!40111 SET SQL_NOTES=@OLD_SQL_NOTES */;


-- -------------------------------------------------------------
--  旧库结构迁移（列名统一 / 冗余字段清理，可重复执行）
-- -------------------------------------------------------------

-- 消息表：from_user_id/to_user_id -> sender_id/receiver_id
SET @ddl = IF((SELECT COUNT(*) FROM information_schema.table_constraints WHERE constraint_schema = DATABASE() AND table_name = 'message' AND constraint_name = 'fk_message_from') > 0, 'ALTER TABLE `message` DROP FOREIGN KEY `fk_message_from`', 'SELECT 1');
PREPARE stmt FROM @ddl;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

SET @ddl = IF((SELECT COUNT(*) FROM information_schema.table_constraints WHERE constraint_schema = DATABASE() AND table_name = 'message' AND constraint_name = 'fk_message_to') > 0, 'ALTER TABLE `message` DROP FOREIGN KEY `fk_message_to`', 'SELECT 1');
PREPARE stmt FROM @ddl;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

SET @ddl = IF((SELECT COUNT(*) FROM information_schema.columns WHERE table_schema = DATABASE() AND table_name = 'message' AND column_name = 'from_user_id') > 0, 'ALTER TABLE `message` CHANGE COLUMN `from_user_id` `sender_id` bigint(20) DEFAULT NULL', 'SELECT 1');
PREPARE stmt FROM @ddl;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

SET @ddl = IF((SELECT COUNT(*) FROM information_schema.columns WHERE table_schema = DATABASE() AND table_name = 'message' AND column_name = 'to_user_id') > 0, 'ALTER TABLE `message` CHANGE COLUMN `to_user_id` `receiver_id` bigint(20) NOT NULL', 'SELECT 1');
PREPARE stmt FROM @ddl;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

-- 评价表：from/to -> reviewer/reviewee，删除冗余展示字段
SET @ddl = IF((SELECT COUNT(*) FROM information_schema.table_constraints WHERE constraint_schema = DATABASE() AND table_name = 'review' AND constraint_name = 'fk_review_from') > 0, 'ALTER TABLE `review` DROP FOREIGN KEY `fk_review_from`', 'SELECT 1');
PREPARE stmt FROM @ddl;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

SET @ddl = IF((SELECT COUNT(*) FROM information_schema.table_constraints WHERE constraint_schema = DATABASE() AND table_name = 'review' AND constraint_name = 'fk_review_to') > 0, 'ALTER TABLE `review` DROP FOREIGN KEY `fk_review_to`', 'SELECT 1');
PREPARE stmt FROM @ddl;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

SET @ddl = IF((SELECT COUNT(*) FROM information_schema.columns WHERE table_schema = DATABASE() AND table_name = 'review' AND column_name = 'from_user_id') > 0, 'ALTER TABLE `review` CHANGE COLUMN `from_user_id` `reviewer_id` bigint(20) NOT NULL', 'SELECT 1');
PREPARE stmt FROM @ddl;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

SET @ddl = IF((SELECT COUNT(*) FROM information_schema.columns WHERE table_schema = DATABASE() AND table_name = 'review' AND column_name = 'to_user_id') > 0, 'ALTER TABLE `review` CHANGE COLUMN `to_user_id` `reviewee_id` bigint(20) NOT NULL', 'SELECT 1');
PREPARE stmt FROM @ddl;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

SET @ddl = IF((SELECT COUNT(*) FROM information_schema.columns WHERE table_schema = DATABASE() AND table_name = 'review' AND column_name = 'from_role') > 0, 'ALTER TABLE `review` CHANGE COLUMN `from_role` `reviewer_role` varchar(20) COLLATE utf8mb4_general_ci DEFAULT NULL', 'SELECT 1');
PREPARE stmt FROM @ddl;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

-- 操作日志：admin_id/admin_name/job_title -> operator_id/operator_name/object_title
SET @ddl = IF((SELECT COUNT(*) FROM information_schema.table_constraints WHERE constraint_schema = DATABASE() AND table_name = 'audit_log' AND constraint_name = 'fk_audit_admin') > 0, 'ALTER TABLE `audit_log` DROP FOREIGN KEY `fk_audit_admin`', 'SELECT 1');
PREPARE stmt FROM @ddl;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

SET @ddl = IF((SELECT COUNT(*) FROM information_schema.columns WHERE table_schema = DATABASE() AND table_name = 'audit_log' AND column_name = 'admin_id') > 0, 'ALTER TABLE `audit_log` CHANGE COLUMN `admin_id` `operator_id` bigint(20) DEFAULT NULL', 'SELECT 1');
PREPARE stmt FROM @ddl;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

SET @ddl = IF((SELECT COUNT(*) FROM information_schema.columns WHERE table_schema = DATABASE() AND table_name = 'audit_log' AND column_name = 'admin_name') > 0, 'ALTER TABLE `audit_log` CHANGE COLUMN `admin_name` `operator_name` varchar(50) COLLATE utf8mb4_general_ci DEFAULT NULL', 'SELECT 1');
PREPARE stmt FROM @ddl;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

SET @ddl = IF((SELECT COUNT(*) FROM information_schema.columns WHERE table_schema = DATABASE() AND table_name = 'audit_log' AND column_name = 'job_title') > 0, 'ALTER TABLE `audit_log` CHANGE COLUMN `job_title` `object_title` varchar(120) COLLATE utf8mb4_general_ci DEFAULT NULL', 'SELECT 1');
PREPARE stmt FROM @ddl;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

-- 删除冗余展示字段（名称由关联表实时填充）
SET @ddl = IF((SELECT COUNT(*) FROM information_schema.columns WHERE table_schema = DATABASE() AND table_name = 'job' AND column_name = 'employer_name') > 0, 'ALTER TABLE `job` DROP COLUMN `employer_name`', 'SELECT 1');
PREPARE stmt FROM @ddl;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

SET @ddl = IF((SELECT COUNT(*) FROM information_schema.columns WHERE table_schema = DATABASE() AND table_name = 'job_application' AND column_name = 'job_title') > 0, 'ALTER TABLE `job_application` DROP COLUMN `job_title`', 'SELECT 1');
PREPARE stmt FROM @ddl;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

SET @ddl = IF((SELECT COUNT(*) FROM information_schema.columns WHERE table_schema = DATABASE() AND table_name = 'attendance' AND column_name = 'job_title') > 0, 'ALTER TABLE `attendance` DROP COLUMN `job_title`', 'SELECT 1');
PREPARE stmt FROM @ddl;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

SET @ddl = IF((SELECT COUNT(*) FROM information_schema.columns WHERE table_schema = DATABASE() AND table_name = 'salary_record' AND column_name = 'student_name') > 0, 'ALTER TABLE `salary_record` DROP COLUMN `student_name`', 'SELECT 1');
PREPARE stmt FROM @ddl;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

SET @ddl = IF((SELECT COUNT(*) FROM information_schema.columns WHERE table_schema = DATABASE() AND table_name = 'salary_record' AND column_name = 'job_title') > 0, 'ALTER TABLE `salary_record` DROP COLUMN `job_title`', 'SELECT 1');
PREPARE stmt FROM @ddl;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

SET @ddl = IF((SELECT COUNT(*) FROM information_schema.columns WHERE table_schema = DATABASE() AND table_name = 'review' AND column_name = 'target_name') > 0, 'ALTER TABLE `review` DROP COLUMN `target_name`', 'SELECT 1');
PREPARE stmt FROM @ddl;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

SET @ddl = IF((SELECT COUNT(*) FROM information_schema.columns WHERE table_schema = DATABASE() AND table_name = 'review' AND column_name = 'job_title') > 0, 'ALTER TABLE `review` DROP COLUMN `job_title`', 'SELECT 1');
PREPARE stmt FROM @ddl;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;


-- -------------------------------------------------------------
--  唯一性约束（用户名 / 手机号 / 学号 / 身份证 / 营业执照号）
--  重复执行时自动跳过已存在的索引
-- -------------------------------------------------------------
SET @ddl = IF((SELECT COUNT(*) FROM information_schema.statistics WHERE table_schema = DATABASE() AND table_name = 'sys_user' AND index_name = 'uk_user_phone') = 0, 'ALTER TABLE `sys_user` ADD UNIQUE KEY `uk_user_phone` (`phone`)', 'SELECT 1');
PREPARE stmt FROM @ddl;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

SET @ddl = IF((SELECT COUNT(*) FROM information_schema.statistics WHERE table_schema = DATABASE() AND table_name = 'student_profile' AND index_name = 'uk_student_no') = 0, 'ALTER TABLE `student_profile` ADD UNIQUE KEY `uk_student_no` (`student_no`)', 'SELECT 1');
PREPARE stmt FROM @ddl;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

SET @ddl = IF((SELECT COUNT(*) FROM information_schema.statistics WHERE table_schema = DATABASE() AND table_name = 'student_profile' AND index_name = 'uk_student_id_card') = 0, 'ALTER TABLE `student_profile` ADD UNIQUE KEY `uk_student_id_card` (`id_card_masked`)', 'SELECT 1');
PREPARE stmt FROM @ddl;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

SET @ddl = IF((SELECT COUNT(*) FROM information_schema.statistics WHERE table_schema = DATABASE() AND table_name = 'employer_profile' AND index_name = 'uk_employer_license') = 0, 'ALTER TABLE `employer_profile` ADD UNIQUE KEY `uk_employer_license` (`license_no`)', 'SELECT 1');
PREPARE stmt FROM @ddl;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;


-- -------------------------------------------------------------
--  种子数据
-- -------------------------------------------------------------


/*!40101 SET @OLD_CHARACTER_SET_CLIENT=@@CHARACTER_SET_CLIENT */;
/*!40101 SET @OLD_CHARACTER_SET_RESULTS=@@CHARACTER_SET_RESULTS */;
/*!40101 SET @OLD_COLLATION_CONNECTION=@@COLLATION_CONNECTION */;
 SET NAMES utf8mb4 ;
/*!40103 SET @OLD_TIME_ZONE=@@TIME_ZONE */;
/*!40103 SET TIME_ZONE='+00:00' */;
/*!40014 SET @OLD_UNIQUE_CHECKS=@@UNIQUE_CHECKS, UNIQUE_CHECKS=0 */;
/*!40014 SET @OLD_FOREIGN_KEY_CHECKS=@@FOREIGN_KEY_CHECKS, FOREIGN_KEY_CHECKS=0 */;
/*!40101 SET @OLD_SQL_MODE=@@SQL_MODE, SQL_MODE='NO_AUTO_VALUE_ON_ZERO' */;
/*!40111 SET @OLD_SQL_NOTES=@@SQL_NOTES, SQL_NOTES=0 */;

LOCK TABLES `attendance` WRITE;
/*!40000 ALTER TABLE `attendance` DISABLE KEYS */;
INSERT IGNORE INTO `attendance` (`duration_minutes`, `application_id`, `check_in_time`, `check_out_time`, `employer_id`, `id`, `job_id`, `student_id`, `status`, `note`) VALUES (180,1,'2026-10-24 14:00:00.000000','2026-10-24 17:00:00.000000',4,1,1,2,'FINISHED',NULL),(175,1,'2026-10-25 14:00:00.000000','2026-10-25 16:55:00.000000',4,2,1,2,'FINISHED',NULL),(175,1,'2026-10-26 14:10:00.000000','2026-10-26 17:05:00.000000',4,3,1,2,'FINISHED',NULL),(180,1,'2026-10-27 14:00:00.000000','2026-10-27 17:00:00.000000',4,4,1,2,'FINISHED',NULL),(180,1,'2026-10-30 13:37:00.000000','2026-10-30 16:37:00.000000',4,5,1,2,'FINISHED',NULL);
/*!40000 ALTER TABLE `attendance` ENABLE KEYS */;
UNLOCK TABLES;

LOCK TABLES `audit_log` WRITE;
/*!40000 ALTER TABLE `audit_log` DISABLE KEYS */;
INSERT IGNORE INTO `audit_log` (`operator_id`, `created_at`, `id`, `job_id`, `action`, `operator_name`, `object_title`, `reason`) VALUES (1,'2026-10-18 17:37:21.592288',1,1,'PASS','系统管理员','图书整理助理','岗位信息完整，薪资符合校内勤工助学标准'),(1,'2026-10-19 17:37:21.592288',2,2,'PASS','系统管理员','图书借还服务台值班员','岗位职责清晰，工作时间合理'),(1,'2026-10-23 17:37:21.592288',3,6,'PASS','系统管理员','文创商店店员','单位资质齐全，审核通过');
/*!40000 ALTER TABLE `audit_log` ENABLE KEYS */;
UNLOCK TABLES;

LOCK TABLES `employer_profile` WRITE;
/*!40000 ALTER TABLE `employer_profile` DISABLE KEYS */;
INSERT IGNORE INTO `employer_profile` (`verified`, `id`, `user_id`, `phone`, `contact`, `company_name`, `license_no`, `address`, `description`) VALUES (_binary '',1,4,'13900139001','张老师','图书馆流通部','XY-2024-0118','中心图书馆一层','负责图书馆流通服务与校内勤工助学岗位的招募管理，长期提供图书整理、读者服务等实践岗位。'),(_binary '',2,5,'13900139002','王店长','校园文创商店','XY-2023-0072','大学生活动中心一层','校园文创商店负责文创产品设计与销售，同时运营校园咖啡角与线上商城，欢迎有创意、有责任心的同学加入。');
/*!40000 ALTER TABLE `employer_profile` ENABLE KEYS */;
UNLOCK TABLES;

LOCK TABLES `job` WRITE;
/*!40000 ALTER TABLE `job` DISABLE KEYS */;
INSERT IGNORE INTO `job` (`headcount`, `salary_amount`, `urgent`, `audit_time`, `created_at`, `employer_id`, `id`, `salary_unit`, `salary_type`, `status`, `category`, `work_time`, `location`, `title`, `description`, `reject_reason`, `requirements`) VALUES (4,18.00,_binary '','2026-10-18 01:37:21.592288','2026-10-17 17:37:21.592288',4,1,'小时','HOURLY','PUBLISHED','图书馆','周一至周五 14:00-17:00','中心图书馆二层书库','图书整理助理','负责图书归架、书库整理与读者咨询引导，工作环境安静，适合细心耐心的同学。',NULL,'在校本科生，每周可到岗不少于 8 小时，能长期稳定参与。'),(3,16.00,_binary '\0','2026-10-19 01:37:21.592288','2026-10-18 17:37:21.592288',4,2,'小时','HOURLY','PUBLISHED','图书馆','周一至周日 排班制，每次 3 小时','中心图书馆一层服务台','图书借还服务台值班员','负责借还书登记、读者证办理与自助设备引导，岗前提供统一培训。',NULL,'普通话流利，有服务意识，能适应轮班。'),(2,120.00,_binary '\0','2026-10-29 01:37:21.592288','2026-10-28 17:37:21.592288',4,3,'天','DAILY','PUBLISHED','行政','周一至周五 09:00-16:00','图书馆行政办公室','馆藏档案数字化助理','协助馆藏档案扫描、编号与电子台账录入，工作内容规范清晰。',NULL,'熟悉办公软件，打字速度较快，做事细致。'),(4,100.00,_binary '\0','2026-10-22 01:37:21.592288','2026-10-21 17:37:21.592288',4,4,'天','DAILY','PUBLISHED','活动','周六 09:00-17:00','校园书店及图书馆大厅','阅读推广活动执行志愿者','参与读书分享会、书展的现场布置与签到引导，可积累活动执行经验。',NULL,'沟通表达良好，有活动组织经验者优先。'),(2,25.00,_binary '\0','2026-10-23 01:37:21.592288','2026-10-22 17:37:21.592288',4,5,'小时','HOURLY','PUBLISHED','助教','每周二、周四 19:00-21:00','中心图书馆电子阅览室','信息素养课程助教','协助授课教师准备机房、答疑并统计课堂签到，适合计算机相关专业学生。',NULL,'熟悉常用检索工具与办公软件，成绩良好。'),(2,15.00,_binary '\0','2026-10-24 01:37:21.592288','2026-10-23 17:37:21.592288',5,6,'小时','HOURLY','PUBLISHED','文创','周末 10:00-18:00','大学生活动中心一层','文创商店店员','负责店内商品陈列、收银与顾客接待，可了解文创产品的运营流程。',NULL,'形象整洁、沟通主动，有零售经验者优先。'),(2,20.00,_binary '\0','2026-10-25 01:37:21.592288','2026-10-24 17:37:21.592288',5,7,'小时','HOURLY','PUBLISHED','文创','每周 6 小时，时间灵活','大学生活动中心设计工位','文创产品设计助理','参与校园文创产品的图案设计与打样跟进，作品可署名。',NULL,'熟悉 PS / AI 等设计软件，有作品集者优先。'),(3,16.00,_binary '','2026-10-26 01:37:21.592288','2026-10-25 17:37:21.592288',5,8,'小时','HOURLY','PUBLISHED','餐饮','工作日 12:00-14:00、17:00-19:00','大学生活动中心咖啡角','校园咖啡角服务员','负责饮品制作辅助、点单收银与桌面清洁，提供岗前培训。',NULL,'身体健康，能适应站立工作，有餐饮经验优先。'),(1,1200.00,_binary '\0','2026-10-27 01:37:21.592288','2026-10-26 17:37:21.592288',4,9,'月','MONTHLY','PUBLISHED','实验室','每周 8 小时，时间灵活','图书馆古籍修复实验室','古籍修复实验室助理','协助整理修复工具、登记实验耗材，并配合老师完成简单修复辅助工作。',NULL,'做事耐心细致，对手工与文献保护有兴趣。'),(1,22.00,_binary '\0','2026-10-28 01:37:21.592288','2026-10-27 17:37:21.592288',5,10,'小时','HOURLY','PUBLISHED','技术','每周 6 小时，可远程','线上 / 大学生活动中心','线上商城运营助理','负责商城商品上架、图文排版与订单数据整理，可参与运营方案讨论。',NULL,'熟悉 Excel 与图片处理，有电商运营经验者优先。'),(5,120.00,_binary '',NULL,'2026-10-29 17:37:21.592288',5,11,'天','DAILY','PENDING','活动','迎新周 08:00-17:00','学校南门迎新广场','新生迎新活动现场协助','协助迎新摊位布置、行李搬运指引与新同学咨询答疑。',NULL,'能连续到岗，吃苦耐劳，服从现场安排。'),(1,20.00,_binary '\0',NULL,'2026-10-30 12:37:21.592288',5,12,'小时','HOURLY','PENDING','文创','每周 5 小时，时间灵活','大学生活动中心一层','文创市集新媒体运营助理','负责文创市集的小红书与公众号内容策划、拍摄与发布。',NULL,'有新媒体运营或摄影经验者优先，可提供作品。'),(2,110.00,_binary '\0',NULL,'2026-10-04 17:37:21.592288',4,13,'天','DAILY','CLOSED','图书馆','寒假期间 09:00-17:00','中心图书馆各书库','寒假图书盘点专员','寒假期间协助完成全馆图书盘点与数据核对。',NULL,'能全程参与寒假工作，认真负责。');
/*!40000 ALTER TABLE `job` ENABLE KEYS */;
UNLOCK TABLES;

LOCK TABLES `job_application` WRITE;
/*!40000 ALTER TABLE `job_application` DISABLE KEYS */;
INSERT IGNORE INTO `job_application` (`created_at`, `employer_id`, `handled_at`, `id`, `job_id`, `student_id`, `status`, `reply`, `cover_letter`) VALUES ('2026-10-20 17:37:21.592288',4,'2026-10-21 17:37:21.592288',1,1,2,'HIRED','已录用，请按排班表到岗','我是信息工程学院计算机专业学生，熟悉图书分类与上架流程，做事细致，希望利用课余时间参与图书馆整理工作。'),('2026-10-29 17:37:21.592288',4,NULL,2,3,2,'PENDING',NULL,'平时经常使用办公软件整理资料，打字速度快，可以保证每周三个半天的到岗时间。'),('2026-10-25 17:37:21.592288',5,'2026-10-26 17:37:21.592288',3,6,2,'REJECTED','该岗位优先考虑设计相关专业同学，感谢你的投递。','希望在课余时间体验零售与顾客服务工作，锻炼沟通能力。'),('2026-10-28 17:37:21.592288',5,NULL,4,6,3,'PENDING',NULL,'我是视觉传达设计专业学生，对文创商品陈列与销售很感兴趣，周末时间充足。'),('2026-10-26 17:37:21.592288',5,'2026-10-27 17:37:21.592288',5,7,3,'APPROVED','简历初审通过，等待录用通知。','有插画与平面设计经验，可提供作品集，希望参与校园文创产品设计。');
/*!40000 ALTER TABLE `job_application` ENABLE KEYS */;
UNLOCK TABLES;

LOCK TABLES `message` WRITE;
/*!40000 ALTER TABLE `message` DISABLE KEYS */;
INSERT IGNORE INTO `message` (`read_flag`, `created_at`, `sender_id`, `id`, `receiver_id`, `type`, `title`, `content`) VALUES (b'0','2026-10-21 17:37:21',4,1,2,'APPLICATION','录用通知','恭喜！你已被《图书整理助理》录用，请按排班表于周一 14:00 到中心图书馆二层书库报到。'),(b'1','2026-10-22 17:37:21',4,2,2,'SALARY','薪资发放通知','你在岗位《图书整理助理》的 2026-09 薪资 549.00 元已发放，请查收。'),(b'1','2026-10-26 17:37:21',4,3,2,'APPLICATION','申请结果通知','你申请的岗位《文创商店店员》未通过：该岗位优先考虑设计相关专业同学，感谢你的投递。'),(b'1','2026-10-23 17:37:21',1,4,2,'SYSTEM','公告：关于2026年秋季学期勤工助学岗位申报的通知','各用人单位即日起可在平台发布2026年秋季学期勤工助学岗位，岗位经管理员审核通过后上架。'),(b'0','2026-10-29 10:00:00',4,5,2,'SALARY','薪资到账提醒','你在岗位《图书整理助理》的 2026-10 薪资 540.00 元已发放，请注意查收。'),(b'1','2026-10-28 09:12:00',4,6,2,'APPLICATION','排班调整通知','本周四下午的图书整理班次调整到 15:00-17:00，请留意打卡时间。'),(b'0','2026-10-27 18:20:00',4,7,2,'AUDIT','考勤提醒','你 10 月 26 日的考勤记录已确认，工时 2 小时 55 分钟。'),(b'0','2026-10-26 08:30:00',1,8,2,'SYSTEM','岗位推荐','根据你的专业，为你推荐《校园新媒体运营助理》，可在岗位大厅查看。'),(b'1','2026-10-25 20:00:00',1,9,2,'SYSTEM','评价邀请','你已完成《图书整理助理》岗位，欢迎对雇主进行评价。'),(b'1','2026-10-24 21:10:00',1,10,2,'SYSTEM','账号安全提醒','你的账号已在新设备登录，如非本人操作请及时修改密码。'),(b'1','2026-10-29 11:00:00',5,11,3,'APPLICATION','申请已受理','你申请的《文创商店店员》已受理，请等待雇主审核。'),(b'0','2026-10-28 14:00:00',5,12,3,'APPLICATION','面试通知','请于 10 月 30 日 15:00 到文创商店参加面试。'),(b'1','2026-10-27 16:00:00',5,13,3,'APPLICATION','申请未通过','你申请的《活动摄影助理》未通过，可继续关注其他岗位。'),(b'0','2026-10-26 10:00:00',5,14,3,'SALARY','薪资发放通知','你的 2026-09 薪资 320.00 元已发放，请查收。'),(b'0','2026-10-24 09:00:00',1,15,3,'SYSTEM','实名认证提醒','完成实名认证后可申请更多校内岗位。'),(b'1','2026-10-20 10:00:00',1,16,3,'SYSTEM','公告：勤工俭学安全须知','校外岗位请注意人身与财产安全，遇到问题及时联系学校。'),(b'0','2026-10-29 09:30:00',2,17,4,'APPLICATION','新的岗位申请','林晓雨申请了你的《图书整理助理》岗位，请及时处理。'),(b'0','2026-10-28 17:00:00',3,18,4,'APPLICATION','新的岗位申请','陈子昂申请了你的《前台接待助理》岗位，请及时处理。'),(b'1','2026-10-22 14:00:00',1,19,4,'SYSTEM','岗位审核通过','你发布的《图书整理助理》已通过审核并上架。'),(b'0','2026-10-30 08:00:00',1,20,4,'SALARY','结算提醒','10 月薪资账单可生成了，请及时核对。'),(b'1','2026-10-26 10:00:00',1,21,4,'SYSTEM','评价提醒','学生已完成评价，请查看评价详情。'),(b'1','2026-10-24 22:00:00',1,22,4,'SYSTEM','账号安全提醒','你的账号已在新设备登录，如非本人操作请及时修改密码。'),(b'0','2026-10-29 15:30:00',3,23,5,'APPLICATION','新的岗位申请','陈子昂申请了你的《文创商店店员》岗位，请及时处理。'),(b'0','2026-10-27 11:00:00',1,24,5,'SYSTEM','岗位审核未通过','你发布的《活动摄影助理》未通过，原因：安全说明不完整。'),(b'0','2026-10-30 08:30:00',1,25,5,'SALARY','结算提醒','本月薪资账单尚未确认发放，请及时处理。'),(b'1','2026-10-25 10:00:00',1,26,5,'SYSTEM','评价提醒','收到新的雇主评价，请查看。'),(b'1','2026-10-20 09:00:00',1,27,5,'SYSTEM','公告：2026 秋季岗位申报','请于 11 月 5 日前完成岗位申报。'),(b'1','2026-10-18 20:00:00',1,28,5,'SYSTEM','账号安全提醒','请妥善保管账号密码，勿向他人透露。'),(b'0','2026-10-30 08:00:00',4,29,1,'AUDIT','待审核岗位提醒','有 2 个新岗位等待审核，请及时处理。'),(b'1','2026-10-29 18:00:00',5,30,1,'AUDIT','用户注册提醒','新注册雇主 1 个，请关注资质审核。'),(b'1','2026-10-28 07:00:00',NULL,31,1,'SYSTEM','系统巡检完成','平台日常巡检完成，无异常。'),(b'1','2026-10-27 03:00:00',NULL,32,1,'SYSTEM','数据备份完成','今日数据备份已完成。'),(b'1','2026-10-26 18:00:00',NULL,33,1,'AUDIT','审核统计','本周共审核岗位 3 个，全部处理完毕。'),(b'1','2026-10-23 10:00:00',NULL,34,1,'SYSTEM','公告发布成功','你发布的《关于2026年秋季学期勤工助学岗位申报的通知》已生效。');
/*!40000 ALTER TABLE `message` ENABLE KEYS */;
UNLOCK TABLES;

LOCK TABLES `notice` WRITE;
/*!40000 ALTER TABLE `notice` DISABLE KEYS */;
INSERT IGNORE INTO `notice` (`created_at`, `id`, `publisher_id`, `type`, `publisher_name`, `title`, `content`) VALUES ('2026-10-23 17:37:21.592288',1,1,'ANNOUNCEMENT','系统管理员','关于2026年秋季学期勤工助学岗位申报的通知','各用人单位即日起可在平台发布2026年秋季学期勤工助学岗位，岗位经管理员审核通过后自动上架。请各单位如实填写岗位职责、工作时间与薪资标准，并于10月31日前完成申报。'),('2026-10-26 17:37:21.592288',2,1,'SYSTEM','系统管理员','勤工助学考勤打卡与工时结算说明','学生到岗后需在平台完成签到与签退，单次工时不足30分钟将标记为异常。每月末由用人单位按打卡时长生成薪资记录，审核确认后发放。如遇打卡异常，请及时联系用人部门。'),('2026-10-29 17:37:21.592288',3,1,'ANNOUNCEMENT','系统管理员','校园勤工岗位安全提示','请同学们通过平台正规渠道申请岗位，不向任何单位或个人缴纳押金、培训费。工作中注意人身与财产安全，遇到问题可拨打学生资助管理中心电话 0571-8888 1234 咨询。');
/*!40000 ALTER TABLE `notice` ENABLE KEYS */;
UNLOCK TABLES;

LOCK TABLES `review` WRITE;
/*!40000 ALTER TABLE `review` DISABLE KEYS */;
INSERT IGNORE INTO `review` (`rating`, `application_id`, `created_at`, `reviewer_id`, `id`, `job_id`, `reviewee_id`, `reviewer_role`, `content`) VALUES (5,1,'2026-10-28 17:37:21.592288',2,1,1,4,'STUDENT','工作安排清晰，老师很耐心，图书整理流程也很规范，收获很大。'),(5,1,'2026-10-29 17:37:21.592288',4,2,1,2,'EMPLOYER','林晓雨同学到岗准时、细致负责，整理效率高，是位可靠的勤工伙伴。');
/*!40000 ALTER TABLE `review` ENABLE KEYS */;
UNLOCK TABLES;

LOCK TABLES `salary_record` WRITE;
/*!40000 ALTER TABLE `salary_record` DISABLE KEYS */;
INSERT IGNORE INTO `salary_record` (`amount`, `hours`, `rate`, `period`, `application_id`, `created_at`, `employer_id`, `id`, `job_id`, `paid_at`, `student_id`, `status`) VALUES (549.00,30.5,18.00,'2026-09',1,'2026-10-21 17:37:21.592288',4,1,1,'2026-10-22 17:37:21.592288',2,'PAID'),(270.00,15.0,18.00,'2026-10',1,'2026-10-29 17:37:21.592288',4,2,1,NULL,2,'PENDING');
/*!40000 ALTER TABLE `salary_record` ENABLE KEYS */;
UNLOCK TABLES;

LOCK TABLES `student_profile` WRITE;
/*!40000 ALTER TABLE `student_profile` DISABLE KEYS */;
INSERT IGNORE INTO `student_profile` (`verified`, `id`, `user_id`, `grade`, `id_card_masked`, `student_no`, `college`, `major`, `skills`, `bio`) VALUES (_binary '',1,2,'2022级','3301********0327','2022010301','信息工程学院','计算机科学与技术','Java、Python、文档整理、数据录入','性格踏实，有图书馆志愿服务经历，课余时间充裕。'),(_binary '\0',2,3,'2023级',NULL,'2023010215','艺术设计学院','视觉传达设计','Photoshop、Illustrator、插画设计','喜欢设计与摄影，希望参与文创相关的勤工岗位。');
/*!40000 ALTER TABLE `student_profile` ENABLE KEYS */;
UNLOCK TABLES;

LOCK TABLES `sys_user` WRITE;
/*!40000 ALTER TABLE `sys_user` DISABLE KEYS */;
INSERT IGNORE INTO `sys_user` (`credit_score`, `status`, `created_at`, `id`, `role`, `phone`, `real_name`, `username`, `password`, `avatar`) VALUES (100,1,'2026-09-30 17:37:21.592288',1,'ADMIN','13700137000','系统管理员','admin','admin123',NULL),(98,1,'2026-10-10 17:37:21.592288',2,'STUDENT','13800138001','林晓雨','student1','123456',NULL),(100,1,'2026-10-15 17:37:21.592288',3,'STUDENT','13800138002','陈子昂','student2','123456',NULL),(100,1,'2026-10-05 17:37:21.592288',4,'EMPLOYER','13900139001','张建国','employer1','123456',NULL),(100,1,'2026-10-12 17:37:21.592288',5,'EMPLOYER','13900139002','王敏','employer2','123456',NULL);
/*!40000 ALTER TABLE `sys_user` ENABLE KEYS */;
UNLOCK TABLES;

-- -------------------------------------------------------------
--  演示数据补充（覆盖待审核/已驳回岗位、已撤回/已完成/已辞职申请、待发放薪资）
-- -------------------------------------------------------------
INSERT IGNORE INTO `job` (`headcount`, `salary_amount`, `urgent`, `audit_time`, `created_at`, `employer_id`, `id`, `salary_unit`, `salary_type`, `status`, `category`, `work_time`, `location`, `title`, `description`, `reject_reason`, `requirements`) VALUES
(2,20.00,_binary '\0',NULL,'2026-11-20 09:00:00.000000',4,100,'小时','HOURLY','PENDING','实验室','每周 6 小时，时间灵活','图书馆古籍修复实验室','实验室安全巡查助理','协助检查实验室水电与消防设施，登记巡查记录。',NULL,'做事认真，能按排班到岗。'),
(1,18.00,_binary '\0','2026-11-21 10:00:00.000000','2026-11-20 15:00:00.000000',4,101,'小时','HOURLY','REJECTED','图书馆','周一至周五 21:00-22:30','中心图书馆一层','图书馆夜间值守助理','负责闭馆前的秩序维护与设备检查。','岗位工作时间与学校门禁规定冲突，请调整后重新提交。','责任心强，能适应晚间工作。');

INSERT IGNORE INTO `job_application` (`created_at`, `employer_id`, `handled_at`, `id`, `job_id`, `student_id`, `status`, `reply`, `cover_letter`) VALUES
('2026-11-18 10:00:00.000000',4,'2026-11-19 09:00:00.000000',100,2,2,'WITHDRAWN','学生主动撤回申请','希望参与图书馆服务台值班，锻炼沟通能力。'),
('2026-09-01 09:00:00.000000',4,'2026-11-20 18:00:00.000000',101,4,2,'COMPLETED','用工已结束','希望参与阅读推广活动的现场执行。'),
('2026-09-05 09:00:00.000000',4,'2026-11-18 16:00:00.000000',102,5,3,'RESIGNED','学生已辞职','对信息素养课程助教岗位感兴趣。');

INSERT IGNORE INTO `salary_record` (`amount`, `hours`, `rate`, `period`, `application_id`, `created_at`, `employer_id`, `id`, `job_id`, `paid_at`, `student_id`, `status`) VALUES
(200.00,10.0,20.00,'2026-11',101,'2026-11-20 19:00:00.000000',4,100,4,NULL,2,'PENDING');

-- -------------------------------------------------------------
--  业务索引与逻辑外键（重复执行时自动跳过已存在的对象）
-- -------------------------------------------------------------
SET @ddl = IF((SELECT IS_NULLABLE FROM information_schema.columns WHERE table_schema = DATABASE() AND table_name = 'audit_log' AND column_name = 'job_id') = 'NO', 'ALTER TABLE `audit_log` MODIFY `job_id` bigint(20) NULL', 'SELECT 1');
PREPARE stmt FROM @ddl;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

SET @ddl = IF((SELECT COUNT(*) FROM information_schema.statistics WHERE table_schema = DATABASE() AND table_name = 'attendance' AND index_name = 'idx_attendance_time_status') = 0, 'ALTER TABLE `attendance` ADD INDEX `idx_attendance_time_status` (`check_in_time`, `status`)', 'SELECT 1');
PREPARE stmt FROM @ddl;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

SET @ddl = IF((SELECT COUNT(*) FROM information_schema.statistics WHERE table_schema = DATABASE() AND table_name = 'attendance' AND index_name = 'idx_attendance_application') = 0, 'ALTER TABLE `attendance` ADD INDEX `idx_attendance_application` (`application_id`)', 'SELECT 1');
PREPARE stmt FROM @ddl;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

SET @ddl = IF((SELECT COUNT(*) FROM information_schema.statistics WHERE table_schema = DATABASE() AND table_name = 'job' AND index_name = 'idx_job_employer') = 0, 'ALTER TABLE `job` ADD INDEX `idx_job_employer` (`employer_id`)', 'SELECT 1');
PREPARE stmt FROM @ddl;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

SET @ddl = IF((SELECT COUNT(*) FROM information_schema.statistics WHERE table_schema = DATABASE() AND table_name = 'job_application' AND index_name = 'idx_application_job') = 0, 'ALTER TABLE `job_application` ADD INDEX `idx_application_job` (`job_id`)', 'SELECT 1');
PREPARE stmt FROM @ddl;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

SET @ddl = IF((SELECT COUNT(*) FROM information_schema.statistics WHERE table_schema = DATABASE() AND table_name = 'job_application' AND index_name = 'idx_application_student') = 0, 'ALTER TABLE `job_application` ADD INDEX `idx_application_student` (`student_id`)', 'SELECT 1');
PREPARE stmt FROM @ddl;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

SET @ddl = IF((SELECT COUNT(*) FROM information_schema.statistics WHERE table_schema = DATABASE() AND table_name = 'salary_record' AND index_name = 'idx_salary_employer_period') = 0, 'ALTER TABLE `salary_record` ADD INDEX `idx_salary_employer_period` (`employer_id`, `period`)', 'SELECT 1');
PREPARE stmt FROM @ddl;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

SET @ddl = IF((SELECT COUNT(*) FROM information_schema.table_constraints WHERE constraint_schema = DATABASE() AND table_name = 'job' AND constraint_name = 'fk_job_employer') = 0, 'ALTER TABLE `job` ADD CONSTRAINT `fk_job_employer` FOREIGN KEY (`employer_id`) REFERENCES `sys_user` (`id`)', 'SELECT 1');
PREPARE stmt FROM @ddl;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

SET @ddl = IF((SELECT COUNT(*) FROM information_schema.table_constraints WHERE constraint_schema = DATABASE() AND table_name = 'job_application' AND constraint_name = 'fk_application_job') = 0, 'ALTER TABLE `job_application` ADD CONSTRAINT `fk_application_job` FOREIGN KEY (`job_id`) REFERENCES `job` (`id`)', 'SELECT 1');
PREPARE stmt FROM @ddl;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

SET @ddl = IF((SELECT COUNT(*) FROM information_schema.table_constraints WHERE constraint_schema = DATABASE() AND table_name = 'job_application' AND constraint_name = 'fk_application_student') = 0, 'ALTER TABLE `job_application` ADD CONSTRAINT `fk_application_student` FOREIGN KEY (`student_id`) REFERENCES `sys_user` (`id`)', 'SELECT 1');
PREPARE stmt FROM @ddl;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

SET @ddl = IF((SELECT COUNT(*) FROM information_schema.table_constraints WHERE constraint_schema = DATABASE() AND table_name = 'job_application' AND constraint_name = 'fk_application_employer') = 0, 'ALTER TABLE `job_application` ADD CONSTRAINT `fk_application_employer` FOREIGN KEY (`employer_id`) REFERENCES `sys_user` (`id`)', 'SELECT 1');
PREPARE stmt FROM @ddl;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

SET @ddl = IF((SELECT COUNT(*) FROM information_schema.table_constraints WHERE constraint_schema = DATABASE() AND table_name = 'attendance' AND constraint_name = 'fk_attendance_application') = 0, 'ALTER TABLE `attendance` ADD CONSTRAINT `fk_attendance_application` FOREIGN KEY (`application_id`) REFERENCES `job_application` (`id`)', 'SELECT 1');
PREPARE stmt FROM @ddl;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

SET @ddl = IF((SELECT COUNT(*) FROM information_schema.table_constraints WHERE constraint_schema = DATABASE() AND table_name = 'attendance' AND constraint_name = 'fk_attendance_job') = 0, 'ALTER TABLE `attendance` ADD CONSTRAINT `fk_attendance_job` FOREIGN KEY (`job_id`) REFERENCES `job` (`id`)', 'SELECT 1');
PREPARE stmt FROM @ddl;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

SET @ddl = IF((SELECT COUNT(*) FROM information_schema.table_constraints WHERE constraint_schema = DATABASE() AND table_name = 'attendance' AND constraint_name = 'fk_attendance_student') = 0, 'ALTER TABLE `attendance` ADD CONSTRAINT `fk_attendance_student` FOREIGN KEY (`student_id`) REFERENCES `sys_user` (`id`)', 'SELECT 1');
PREPARE stmt FROM @ddl;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

SET @ddl = IF((SELECT COUNT(*) FROM information_schema.table_constraints WHERE constraint_schema = DATABASE() AND table_name = 'attendance' AND constraint_name = 'fk_attendance_employer') = 0, 'ALTER TABLE `attendance` ADD CONSTRAINT `fk_attendance_employer` FOREIGN KEY (`employer_id`) REFERENCES `sys_user` (`id`)', 'SELECT 1');
PREPARE stmt FROM @ddl;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

SET @ddl = IF((SELECT COUNT(*) FROM information_schema.table_constraints WHERE constraint_schema = DATABASE() AND table_name = 'salary_record' AND constraint_name = 'fk_salary_application') = 0, 'ALTER TABLE `salary_record` ADD CONSTRAINT `fk_salary_application` FOREIGN KEY (`application_id`) REFERENCES `job_application` (`id`)', 'SELECT 1');
PREPARE stmt FROM @ddl;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

SET @ddl = IF((SELECT COUNT(*) FROM information_schema.table_constraints WHERE constraint_schema = DATABASE() AND table_name = 'salary_record' AND constraint_name = 'fk_salary_job') = 0, 'ALTER TABLE `salary_record` ADD CONSTRAINT `fk_salary_job` FOREIGN KEY (`job_id`) REFERENCES `job` (`id`)', 'SELECT 1');
PREPARE stmt FROM @ddl;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

SET @ddl = IF((SELECT COUNT(*) FROM information_schema.table_constraints WHERE constraint_schema = DATABASE() AND table_name = 'salary_record' AND constraint_name = 'fk_salary_student') = 0, 'ALTER TABLE `salary_record` ADD CONSTRAINT `fk_salary_student` FOREIGN KEY (`student_id`) REFERENCES `sys_user` (`id`)', 'SELECT 1');
PREPARE stmt FROM @ddl;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

SET @ddl = IF((SELECT COUNT(*) FROM information_schema.table_constraints WHERE constraint_schema = DATABASE() AND table_name = 'salary_record' AND constraint_name = 'fk_salary_employer') = 0, 'ALTER TABLE `salary_record` ADD CONSTRAINT `fk_salary_employer` FOREIGN KEY (`employer_id`) REFERENCES `sys_user` (`id`)', 'SELECT 1');
PREPARE stmt FROM @ddl;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

SET @ddl = IF((SELECT COUNT(*) FROM information_schema.table_constraints WHERE constraint_schema = DATABASE() AND table_name = 'student_profile' AND constraint_name = 'fk_student_user') = 0, 'ALTER TABLE `student_profile` ADD CONSTRAINT `fk_student_user` FOREIGN KEY (`user_id`) REFERENCES `sys_user` (`id`)', 'SELECT 1');
PREPARE stmt FROM @ddl;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

SET @ddl = IF((SELECT COUNT(*) FROM information_schema.table_constraints WHERE constraint_schema = DATABASE() AND table_name = 'employer_profile' AND constraint_name = 'fk_employer_user') = 0, 'ALTER TABLE `employer_profile` ADD CONSTRAINT `fk_employer_user` FOREIGN KEY (`user_id`) REFERENCES `sys_user` (`id`)', 'SELECT 1');
PREPARE stmt FROM @ddl;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

SET @ddl = IF((SELECT COUNT(*) FROM information_schema.table_constraints WHERE constraint_schema = DATABASE() AND table_name = 'message' AND constraint_name = 'fk_message_from') = 0, 'ALTER TABLE `message` ADD CONSTRAINT `fk_message_from` FOREIGN KEY (`sender_id`) REFERENCES `sys_user` (`id`)', 'SELECT 1');
PREPARE stmt FROM @ddl;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

SET @ddl = IF((SELECT COUNT(*) FROM information_schema.table_constraints WHERE constraint_schema = DATABASE() AND table_name = 'message' AND constraint_name = 'fk_message_to') = 0, 'ALTER TABLE `message` ADD CONSTRAINT `fk_message_to` FOREIGN KEY (`receiver_id`) REFERENCES `sys_user` (`id`)', 'SELECT 1');
PREPARE stmt FROM @ddl;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

SET @ddl = IF((SELECT COUNT(*) FROM information_schema.table_constraints WHERE constraint_schema = DATABASE() AND table_name = 'notice' AND constraint_name = 'fk_notice_publisher') = 0, 'ALTER TABLE `notice` ADD CONSTRAINT `fk_notice_publisher` FOREIGN KEY (`publisher_id`) REFERENCES `sys_user` (`id`)', 'SELECT 1');
PREPARE stmt FROM @ddl;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

SET @ddl = IF((SELECT COUNT(*) FROM information_schema.table_constraints WHERE constraint_schema = DATABASE() AND table_name = 'review' AND constraint_name = 'fk_review_application') = 0, 'ALTER TABLE `review` ADD CONSTRAINT `fk_review_application` FOREIGN KEY (`application_id`) REFERENCES `job_application` (`id`)', 'SELECT 1');
PREPARE stmt FROM @ddl;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

SET @ddl = IF((SELECT COUNT(*) FROM information_schema.table_constraints WHERE constraint_schema = DATABASE() AND table_name = 'review' AND constraint_name = 'fk_review_job') = 0, 'ALTER TABLE `review` ADD CONSTRAINT `fk_review_job` FOREIGN KEY (`job_id`) REFERENCES `job` (`id`)', 'SELECT 1');
PREPARE stmt FROM @ddl;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

SET @ddl = IF((SELECT COUNT(*) FROM information_schema.table_constraints WHERE constraint_schema = DATABASE() AND table_name = 'review' AND constraint_name = 'fk_review_from') = 0, 'ALTER TABLE `review` ADD CONSTRAINT `fk_review_from` FOREIGN KEY (`reviewer_id`) REFERENCES `sys_user` (`id`)', 'SELECT 1');
PREPARE stmt FROM @ddl;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

SET @ddl = IF((SELECT COUNT(*) FROM information_schema.table_constraints WHERE constraint_schema = DATABASE() AND table_name = 'review' AND constraint_name = 'fk_review_to') = 0, 'ALTER TABLE `review` ADD CONSTRAINT `fk_review_to` FOREIGN KEY (`reviewee_id`) REFERENCES `sys_user` (`id`)', 'SELECT 1');
PREPARE stmt FROM @ddl;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

SET @ddl = IF((SELECT COUNT(*) FROM information_schema.table_constraints WHERE constraint_schema = DATABASE() AND table_name = 'audit_log' AND constraint_name = 'fk_audit_job') = 0, 'ALTER TABLE `audit_log` ADD CONSTRAINT `fk_audit_job` FOREIGN KEY (`job_id`) REFERENCES `job` (`id`)', 'SELECT 1');
PREPARE stmt FROM @ddl;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

SET @ddl = IF((SELECT COUNT(*) FROM information_schema.table_constraints WHERE constraint_schema = DATABASE() AND table_name = 'audit_log' AND constraint_name = 'fk_audit_operator') = 0, 'ALTER TABLE `audit_log` ADD CONSTRAINT `fk_audit_operator` FOREIGN KEY (`operator_id`) REFERENCES `sys_user` (`id`)', 'SELECT 1');
PREPARE stmt FROM @ddl;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

/*!40103 SET TIME_ZONE=@OLD_TIME_ZONE */;

/*!40101 SET SQL_MODE=@OLD_SQL_MODE */;
/*!40014 SET FOREIGN_KEY_CHECKS=@OLD_FOREIGN_KEY_CHECKS */;
/*!40014 SET UNIQUE_CHECKS=@OLD_UNIQUE_CHECKS */;
/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
/*!40111 SET SQL_NOTES=@OLD_SQL_NOTES */;


SET FOREIGN_KEY_CHECKS = 1;
-- -------------------------------------------------------------
--  脚本结束
-- -------------------------------------------------------------
