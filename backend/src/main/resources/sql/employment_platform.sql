-- 就业服务平台数据库初始化脚本
-- 创建数据库
CREATE DATABASE IF NOT EXISTS employment_platform DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE employment_platform;

-- 用户基础表
CREATE TABLE sys_user (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '用户ID',
    username VARCHAR(50) NOT NULL UNIQUE COMMENT '用户名',
    password VARCHAR(100) NOT NULL COMMENT '密码',
    real_name VARCHAR(50) COMMENT '真实姓名',
    phone VARCHAR(20) COMMENT '手机号',
    email VARCHAR(100) COMMENT '邮箱',
    avatar VARCHAR(500) COMMENT '头像URL',
    user_type TINYINT NOT NULL COMMENT '用户类型：1-学生 2-企业 3-学校管理员 4-系统管理员',
    status TINYINT DEFAULT 1 COMMENT '状态：0-禁用 1-启用',
    last_login_time DATETIME COMMENT '最后登录时间',
    last_login_ip VARCHAR(50) COMMENT '最后登录IP',
    password_error_count TINYINT DEFAULT 0 COMMENT '密码错误次数',
    account_locked_time DATETIME COMMENT '账户锁定时间',
    created_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted TINYINT DEFAULT 0 COMMENT '逻辑删除：0-未删除 1-已删除',
    INDEX idx_username (username),
    INDEX idx_phone (phone),
    INDEX idx_user_type (user_type),
    INDEX idx_status (status)
) COMMENT '用户基础表';

-- 学生信息表
CREATE TABLE student_info (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '学生信息ID',
    user_id BIGINT NOT NULL COMMENT '用户ID',
    student_no VARCHAR(50) NOT NULL UNIQUE COMMENT '学号',
    school_name VARCHAR(100) COMMENT '学校名称',
    college VARCHAR(100) COMMENT '学院',
    major VARCHAR(100) COMMENT '专业',
    class_name VARCHAR(100) COMMENT '班级',
    grade VARCHAR(20) COMMENT '年级',
    education_level TINYINT COMMENT '学历层次：1-专科 2-本科 3-硕士 4-博士',
    graduation_date DATE COMMENT '毕业时间',
    id_card VARCHAR(20) COMMENT '身份证号',
    gender TINYINT COMMENT '性别：1-男 2-女',
    birth_date DATE COMMENT '出生日期',
    political_status VARCHAR(50) COMMENT '政治面貌',
    native_place VARCHAR(100) COMMENT '籍贯',
    address VARCHAR(200) COMMENT '家庭住址',
    emergency_contact VARCHAR(50) COMMENT '紧急联系人',
    emergency_phone VARCHAR(20) COMMENT '紧急联系人电话',
    verified TINYINT DEFAULT 0 COMMENT '学籍验证状态：0-未验证 1-已验证',
    created_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted TINYINT DEFAULT 0 COMMENT '逻辑删除：0-未删除 1-已删除',
    FOREIGN KEY (user_id) REFERENCES sys_user(id),
    INDEX idx_student_no (student_no),
    INDEX idx_school_major (school_name, major),
    INDEX idx_graduation_date (graduation_date)
) COMMENT '学生信息表';

-- 企业信息表
CREATE TABLE company_info (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '企业信息ID',
    user_id BIGINT NOT NULL COMMENT '用户ID',
    company_name VARCHAR(200) NOT NULL COMMENT '企业名称',
    company_code VARCHAR(50) COMMENT '企业代码',
    legal_person VARCHAR(50) COMMENT '法人代表',
    business_license VARCHAR(500) COMMENT '营业执照URL',
    company_type TINYINT COMMENT '企业类型：1-国企 2-民企 3-外企 4-合资 5-其他',
    industry VARCHAR(100) COMMENT '所属行业',
    company_size TINYINT COMMENT '企业规模：1-50人以下 2-50-200人 3-200-1000人 4-1000人以上',
    registered_capital DECIMAL(15,2) COMMENT '注册资本',
    establishment_date DATE COMMENT '成立时间',
    company_address VARCHAR(300) COMMENT '企业地址',
    company_website VARCHAR(200) COMMENT '企业官网',
    company_description TEXT COMMENT '企业简介',
    contact_person VARCHAR(50) COMMENT '联系人',
    contact_phone VARCHAR(20) COMMENT '联系电话',
    contact_email VARCHAR(100) COMMENT '联系邮箱',
    audit_status TINYINT DEFAULT 0 COMMENT '审核状态：0-待审核 1-审核通过 2-审核拒绝',
    audit_remark TEXT COMMENT '审核备注',
    audit_time DATETIME COMMENT '审核时间',
    auditor_id BIGINT COMMENT '审核人ID',
    created_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted TINYINT DEFAULT 0 COMMENT '逻辑删除：0-未删除 1-已删除',
    FOREIGN KEY (user_id) REFERENCES sys_user(id),
    INDEX idx_company_name (company_name),
    INDEX idx_audit_status (audit_status),
    INDEX idx_industry (industry)
) COMMENT '企业信息表';

-- 学生简历表
CREATE TABLE student_resume (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '简历ID',
    student_id BIGINT NOT NULL COMMENT '学生ID',
    resume_name VARCHAR(100) NOT NULL COMMENT '简历名称',
    is_default TINYINT DEFAULT 0 COMMENT '是否默认简历：0-否 1-是',
    personal_summary TEXT COMMENT '个人简介',
    job_intention VARCHAR(200) COMMENT '求职意向',
    expected_salary VARCHAR(50) COMMENT '期望薪资',
    expected_city VARCHAR(100) COMMENT '期望工作城市',
    work_experience TEXT COMMENT '工作经历（JSON格式）',
    project_experience TEXT COMMENT '项目经历（JSON格式）',
    education_experience TEXT COMMENT '教育经历（JSON格式）',
    skill_tags VARCHAR(500) COMMENT '技能标签',
    certificate_info TEXT COMMENT '证书信息（JSON格式）',
    language_ability TEXT COMMENT '语言能力（JSON格式）',
    hobby_specialty TEXT COMMENT '兴趣爱好',
    self_evaluation TEXT COMMENT '自我评价',
    attachment_url VARCHAR(500) COMMENT '简历附件URL',
    view_count INT DEFAULT 0 COMMENT '浏览次数',
    download_count INT DEFAULT 0 COMMENT '下载次数',
    created_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted TINYINT DEFAULT 0 COMMENT '逻辑删除：0-未删除 1-已删除',
    FOREIGN KEY (student_id) REFERENCES student_info(id),
    INDEX idx_student_id (student_id),
    INDEX idx_job_intention (job_intention)
) COMMENT '学生简历表';

-- 招聘岗位表
CREATE TABLE job_position (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '岗位ID',
    company_id BIGINT NOT NULL COMMENT '企业ID',
    position_name VARCHAR(100) NOT NULL COMMENT '岗位名称',
    position_type VARCHAR(50) COMMENT '岗位类型',
    department VARCHAR(100) COMMENT '所属部门',
    work_location VARCHAR(200) COMMENT '工作地点',
    salary_range VARCHAR(100) COMMENT '薪资范围',
    education_requirement TINYINT COMMENT '学历要求：1-专科 2-本科 3-硕士 4-博士',
    experience_requirement VARCHAR(100) COMMENT '经验要求',
    job_description TEXT COMMENT '岗位描述',
    job_requirements TEXT COMMENT '任职要求',
    welfare_benefits TEXT COMMENT '福利待遇',
    recruit_count INT DEFAULT 1 COMMENT '招聘人数',
    work_type TINYINT COMMENT '工作性质：1-全职 2-兼职 3-实习',
    urgency_level TINYINT DEFAULT 1 COMMENT '紧急程度：1-普通 2-紧急 3-非常紧急',
    skill_tags VARCHAR(500) COMMENT '技能标签',
    contact_person VARCHAR(50) COMMENT '联系人',
    contact_phone VARCHAR(20) COMMENT '联系电话',
    contact_email VARCHAR(100) COMMENT '联系邮箱',
    application_deadline DATE COMMENT '申请截止时间',
    status TINYINT DEFAULT 1 COMMENT '状态：0-下线 1-招聘中 2-暂停招聘 3-已结束',
    audit_status TINYINT DEFAULT 0 COMMENT '审核状态：0-待审核 1-审核通过 2-审核拒绝',
    audit_remark TEXT COMMENT '审核备注',
    audit_time DATETIME COMMENT '审核时间',
    auditor_id BIGINT COMMENT '审核人ID',
    view_count INT DEFAULT 0 COMMENT '浏览次数',
    application_count INT DEFAULT 0 COMMENT '申请次数',
    created_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted TINYINT DEFAULT 0 COMMENT '逻辑删除：0-未删除 1-已删除',
    FOREIGN KEY (company_id) REFERENCES company_info(id),
    INDEX idx_company_id (company_id),
    INDEX idx_position_name (position_name),
    INDEX idx_work_location (work_location),
    INDEX idx_status (status),
    INDEX idx_audit_status (audit_status),
    INDEX idx_application_deadline (application_deadline)
) COMMENT '招聘岗位表';

-- 岗位申请记录表
CREATE TABLE job_application (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '申请记录ID',
    student_id BIGINT NOT NULL COMMENT '学生ID',
    position_id BIGINT NOT NULL COMMENT '岗位ID',
    resume_id BIGINT NOT NULL COMMENT '简历ID',
    cover_letter TEXT COMMENT '求职信',
    application_status TINYINT DEFAULT 1 COMMENT '申请状态：1-已投递 2-简历筛选 3-笔试 4-面试 5-录用 6-拒绝',
    hr_remark TEXT COMMENT 'HR备注',
    interview_time DATETIME COMMENT '面试时间',
    interview_location VARCHAR(200) COMMENT '面试地点',
    interview_type TINYINT COMMENT '面试类型：1-线下 2-线上',
    interview_feedback TEXT COMMENT '面试反馈',
    rejection_reason TEXT COMMENT '拒绝原因',
    created_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted TINYINT DEFAULT 0 COMMENT '逻辑删除：0-未删除 1-已删除',
    FOREIGN KEY (student_id) REFERENCES student_info(id),
    FOREIGN KEY (position_id) REFERENCES job_position(id),
    FOREIGN KEY (resume_id) REFERENCES student_resume(id),
    UNIQUE KEY uk_student_position (student_id, position_id),
    INDEX idx_student_id (student_id),
    INDEX idx_position_id (position_id),
    INDEX idx_application_status (application_status)
) COMMENT '岗位申请记录表';

-- 岗位收藏表
CREATE TABLE job_favorite (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '收藏ID',
    student_id BIGINT NOT NULL COMMENT '学生ID',
    position_id BIGINT NOT NULL COMMENT '岗位ID',
    created_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    FOREIGN KEY (student_id) REFERENCES student_info(id),
    FOREIGN KEY (position_id) REFERENCES job_position(id),
    UNIQUE KEY uk_student_position (student_id, position_id),
    INDEX idx_student_id (student_id),
    INDEX idx_position_id (position_id)
) COMMENT '岗位收藏表';

-- 企业人才库表
CREATE TABLE company_talent_pool (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '人才库ID',
    company_id BIGINT NOT NULL COMMENT '企业ID',
    student_id BIGINT NOT NULL COMMENT '学生ID',
    resume_id BIGINT NOT NULL COMMENT '简历ID',
    tags VARCHAR(200) COMMENT '标签',
    remark TEXT COMMENT '备注',
    rating TINYINT COMMENT '评分：1-5分',
    created_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    FOREIGN KEY (company_id) REFERENCES company_info(id),
    FOREIGN KEY (student_id) REFERENCES student_info(id),
    FOREIGN KEY (resume_id) REFERENCES student_resume(id),
    UNIQUE KEY uk_company_student (company_id, student_id),
    INDEX idx_company_id (company_id),
    INDEX idx_student_id (student_id)
) COMMENT '企业人才库表';

-- 面试题库表
CREATE TABLE interview_question (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '题目ID',
    category VARCHAR(100) NOT NULL COMMENT '题目分类',
    position_type VARCHAR(100) COMMENT '适用岗位类型',
    question_type TINYINT COMMENT '题目类型：1-单选 2-多选 3-问答 4-编程',
    question_title TEXT NOT NULL COMMENT '题目标题',
    question_content TEXT COMMENT '题目内容',
    options TEXT COMMENT '选项（JSON格式）',
    correct_answer TEXT COMMENT '正确答案',
    analysis TEXT COMMENT '答案解析',
    difficulty_level TINYINT DEFAULT 1 COMMENT '难度等级：1-简单 2-中等 3-困难',
    usage_count INT DEFAULT 0 COMMENT '使用次数',
    creator_id BIGINT COMMENT '创建人ID',
    status TINYINT DEFAULT 1 COMMENT '状态：0-禁用 1-启用',
    created_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted TINYINT DEFAULT 0 COMMENT '逻辑删除：0-未删除 1-已删除',
    INDEX idx_category (category),
    INDEX idx_position_type (position_type),
    INDEX idx_difficulty_level (difficulty_level)
) COMMENT '面试题库表';

-- 学生练习记录表
CREATE TABLE student_practice_record (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '练习记录ID',
    student_id BIGINT NOT NULL COMMENT '学生ID',
    question_id BIGINT NOT NULL COMMENT '题目ID',
    student_answer TEXT COMMENT '学生答案',
    is_correct TINYINT COMMENT '是否正确：0-错误 1-正确',
    answer_time INT COMMENT '答题时间（秒）',
    practice_date DATE COMMENT '练习日期',
    created_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    FOREIGN KEY (student_id) REFERENCES student_info(id),
    FOREIGN KEY (question_id) REFERENCES interview_question(id),
    INDEX idx_student_id (student_id),
    INDEX idx_question_id (question_id),
    INDEX idx_practice_date (practice_date)
) COMMENT '学生练习记录表';

-- 线上宣讲会表
CREATE TABLE online_presentation (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '宣讲会ID',
    company_id BIGINT NOT NULL COMMENT '企业ID',
    title VARCHAR(200) NOT NULL COMMENT '宣讲会标题',
    description TEXT COMMENT '宣讲会描述',
    presenter VARCHAR(100) COMMENT '主讲人',
    start_time DATETIME NOT NULL COMMENT '开始时间',
    end_time DATETIME NOT NULL COMMENT '结束时间',
    meeting_url VARCHAR(500) COMMENT '会议链接',
    meeting_password VARCHAR(50) COMMENT '会议密码',
    max_participants INT COMMENT '最大参与人数',
    current_participants INT DEFAULT 0 COMMENT '当前参与人数',
    registration_deadline DATETIME COMMENT '报名截止时间',
    status TINYINT DEFAULT 1 COMMENT '状态：0-取消 1-报名中 2-进行中 3-已结束',
    created_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted TINYINT DEFAULT 0 COMMENT '逻辑删除：0-未删除 1-已删除',
    FOREIGN KEY (company_id) REFERENCES company_info(id),
    INDEX idx_company_id (company_id),
    INDEX idx_start_time (start_time),
    INDEX idx_status (status)
) COMMENT '线上宣讲会表';

-- 宣讲会报名表
CREATE TABLE presentation_registration (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '报名ID',
    presentation_id BIGINT NOT NULL COMMENT '宣讲会ID',
    student_id BIGINT NOT NULL COMMENT '学生ID',
    registration_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '报名时间',
    attendance_status TINYINT DEFAULT 0 COMMENT '出席状态：0-未出席 1-已出席',
    FOREIGN KEY (presentation_id) REFERENCES online_presentation(id),
    FOREIGN KEY (student_id) REFERENCES student_info(id),
    UNIQUE KEY uk_presentation_student (presentation_id, student_id),
    INDEX idx_presentation_id (presentation_id),
    INDEX idx_student_id (student_id)
) COMMENT '宣讲会报名表';

-- 就业协议表
CREATE TABLE employment_agreement (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '协议ID',
    student_id BIGINT NOT NULL COMMENT '学生ID',
    company_id BIGINT NOT NULL COMMENT '企业ID',
    position_id BIGINT COMMENT '岗位ID',
    agreement_no VARCHAR(100) UNIQUE COMMENT '协议编号',
    agreement_type TINYINT COMMENT '协议类型：1-就业协议 2-实习协议',
    salary DECIMAL(10,2) COMMENT '薪资',
    work_location VARCHAR(200) COMMENT '工作地点',
    start_date DATE COMMENT '开始日期',
    end_date DATE COMMENT '结束日期',
    agreement_content TEXT COMMENT '协议内容',
    attachment_url VARCHAR(500) COMMENT '协议附件URL',
    student_signature TINYINT DEFAULT 0 COMMENT '学生签署：0-未签署 1-已签署',
    company_signature TINYINT DEFAULT 0 COMMENT '企业签署：0-未签署 1-已签署',
    school_audit TINYINT DEFAULT 0 COMMENT '学校审核：0-待审核 1-审核通过 2-审核拒绝',
    audit_remark TEXT COMMENT '审核备注',
    audit_time DATETIME COMMENT '审核时间',
    auditor_id BIGINT COMMENT '审核人ID',
    status TINYINT DEFAULT 1 COMMENT '状态：1-草稿 2-待签署 3-已生效 4-已终止',
    created_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted TINYINT DEFAULT 0 COMMENT '逻辑删除：0-未删除 1-已删除',
    FOREIGN KEY (student_id) REFERENCES student_info(id),
    FOREIGN KEY (company_id) REFERENCES company_info(id),
    FOREIGN KEY (position_id) REFERENCES job_position(id),
    INDEX idx_student_id (student_id),
    INDEX idx_company_id (company_id),
    INDEX idx_agreement_no (agreement_no),
    INDEX idx_status (status)
) COMMENT '就业协议表';

-- 系统公告表
CREATE TABLE system_announcement (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '公告ID',
    title VARCHAR(200) NOT NULL COMMENT '公告标题',
    content TEXT NOT NULL COMMENT '公告内容',
    announcement_type TINYINT COMMENT '公告类型：1-系统通知 2-政策发布 3-活动通知',
    target_type TINYINT COMMENT '目标用户：1-全部 2-学生 3-企业 4-学校管理员',
    priority_level TINYINT DEFAULT 1 COMMENT '优先级：1-普通 2-重要 3-紧急',
    publish_time DATETIME COMMENT '发布时间',
    expire_time DATETIME COMMENT '过期时间',
    attachment_url VARCHAR(500) COMMENT '附件URL',
    read_count INT DEFAULT 0 COMMENT '阅读次数',
    status TINYINT DEFAULT 1 COMMENT '状态：0-草稿 1-已发布 2-已下线',
    creator_id BIGINT COMMENT '创建人ID',
    created_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted TINYINT DEFAULT 0 COMMENT '逻辑删除：0-未删除 1-已删除',
    INDEX idx_announcement_type (announcement_type),
    INDEX idx_target_type (target_type),
    INDEX idx_publish_time (publish_time),
    INDEX idx_status (status)
) COMMENT '系统公告表';

-- 公告阅读记录表
CREATE TABLE announcement_read_record (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '阅读记录ID',
    announcement_id BIGINT NOT NULL COMMENT '公告ID',
    user_id BIGINT NOT NULL COMMENT '用户ID',
    read_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '阅读时间',
    FOREIGN KEY (announcement_id) REFERENCES system_announcement(id),
    FOREIGN KEY (user_id) REFERENCES sys_user(id),
    UNIQUE KEY uk_announcement_user (announcement_id, user_id),
    INDEX idx_announcement_id (announcement_id),
    INDEX idx_user_id (user_id)
) COMMENT '公告阅读记录表';

-- 系统操作日志表
CREATE TABLE system_operation_log (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '日志ID',
    user_id BIGINT COMMENT '操作用户ID',
    username VARCHAR(50) COMMENT '操作用户名',
    operation_type VARCHAR(50) COMMENT '操作类型',
    operation_desc VARCHAR(500) COMMENT '操作描述',
    request_method VARCHAR(10) COMMENT '请求方法',
    request_url VARCHAR(500) COMMENT '请求URL',
    request_params TEXT COMMENT '请求参数',
    response_result TEXT COMMENT '响应结果',
    ip_address VARCHAR(50) COMMENT 'IP地址',
    user_agent VARCHAR(500) COMMENT '用户代理',
    execution_time BIGINT COMMENT '执行时间（毫秒）',
    operation_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '操作时间',
    INDEX idx_user_id (user_id),
    INDEX idx_operation_type (operation_type),
    INDEX idx_operation_time (operation_time),
    INDEX idx_ip_address (ip_address)
) COMMENT '系统操作日志表';

-- 文件管理表
CREATE TABLE file_info (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '文件ID',
    file_name VARCHAR(200) NOT NULL COMMENT '文件名',
    original_name VARCHAR(200) COMMENT '原始文件名',
    file_path VARCHAR(500) COMMENT '文件路径',
    file_url VARCHAR(500) COMMENT '文件URL',
    file_size BIGINT COMMENT '文件大小（字节）',
    file_type VARCHAR(50) COMMENT '文件类型',
    mime_type VARCHAR(100) COMMENT 'MIME类型',
    md5_hash VARCHAR(32) COMMENT 'MD5哈希值',
    uploader_id BIGINT COMMENT '上传者ID',
    business_type VARCHAR(50) COMMENT '业务类型',
    business_id BIGINT COMMENT '业务ID',
    download_count INT DEFAULT 0 COMMENT '下载次数',
    is_temp TINYINT DEFAULT 0 COMMENT '是否临时文件：0-否 1-是',
    created_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    deleted TINYINT DEFAULT 0 COMMENT '逻辑删除：0-未删除 1-已删除',
    INDEX idx_uploader_id (uploader_id),
    INDEX idx_business (business_type, business_id),
    INDEX idx_md5_hash (md5_hash),
    INDEX idx_is_temp (is_temp)
) COMMENT '文件管理表';

-- 短信验证码表
CREATE TABLE sms_verify_code (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '验证码ID',
    phone VARCHAR(20) NOT NULL COMMENT '手机号',
    verify_code VARCHAR(10) NOT NULL COMMENT '验证码',
    code_type TINYINT COMMENT '验证码类型：1-注册 2-登录 3-找回密码 4-修改手机号',
    expire_time DATETIME NOT NULL COMMENT '过期时间',
    used TINYINT DEFAULT 0 COMMENT '是否已使用：0-未使用 1-已使用',
    ip_address VARCHAR(50) COMMENT 'IP地址',
    created_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    INDEX idx_phone_type (phone, code_type),
    INDEX idx_expire_time (expire_time)
) COMMENT '短信验证码表';

-- 学籍信息预置表（用于学生注册验证）
CREATE TABLE student_enrollment_info (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT 'ID',
    student_no VARCHAR(50) NOT NULL UNIQUE COMMENT '学号',
    real_name VARCHAR(50) NOT NULL COMMENT '真实姓名',
    id_card VARCHAR(20) COMMENT '身份证号',
    school_name VARCHAR(100) NOT NULL COMMENT '学校名称',
    college VARCHAR(100) COMMENT '学院',
    major VARCHAR(100) COMMENT '专业',
    class_name VARCHAR(100) COMMENT '班级',
    grade VARCHAR(20) COMMENT '年级',
    education_level TINYINT COMMENT '学历层次：1-专科 2-本科 3-硕士 4-博士',
    enrollment_date DATE COMMENT '入学时间',
    graduation_date DATE COMMENT '毕业时间',
    status TINYINT DEFAULT 1 COMMENT '状态：1-在读 2-已毕业 3-休学 4-退学',
    created_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_student_no (student_no),
    INDEX idx_real_name (real_name),
    INDEX idx_school_major (school_name, major)
) COMMENT '学籍信息预置表';

-- 初始化系统管理员账户
INSERT INTO sys_user (username, password, real_name, user_type, status) 
VALUES ('admin', '$2a$10$7JB720yubVSOfvVWdBYoOeymNxqHSiUwvz/lxqJMlTvjNLhpOBdaa', '系统管理员', 4, 1);

-- 创建索引优化查询性能
CREATE INDEX idx_job_position_search ON job_position(position_name, work_location, salary_range, status);
CREATE INDEX idx_student_resume_search ON student_resume(job_intention, skill_tags);
CREATE INDEX idx_application_status_time ON job_application(application_status, created_time);
CREATE INDEX idx_company_audit_time ON company_info(audit_status, created_time);
