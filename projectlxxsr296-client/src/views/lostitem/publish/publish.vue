<template>
	<div class="publish-container">
		<div class="publish-card">
			<h2 class="title">发布失物信息</h2>
			<el-form
				ref="lostItemFormRef"
				:model="lostItem"
				:rules="rules"
				label-position="top"
				@submit.prevent="handleSubmit"
				v-loading="loading"
				element-loading-text="AI解析中"
				:element-loading-spinner="svg"
				element-loading-svg-view-box="-10, -10, 50, 50"
			>
				<!-- 物品名称 -->
				<el-form-item label="物品名称" prop="iazli_title">
					<el-input v-model="lostItem.iazli_title" placeholder="请输入物品名称，例如：黑色双肩包" />
				</el-form-item>

				<!-- 物品分类 -->
				<el-form-item label="物品分类" prop="li_categoryid">
					<el-select v-model="lostItem.li_categoryid" placeholder="请选择物品分类" filterable clearable style="width: 100%">
						<el-option v-for="category in categories" :key="category.id" :label="category.xfcic_name" :value="category.id" />
					</el-select>
				</el-form-item>

				<!-- 物品图片（封面） -->
				<el-form-item label="物品主图" prop="li_cover">
					<UploadImg v-model:imageUrl="lostItem.li_cover" @file-change="handleCoverFileChange" />
				</el-form-item>

				<!-- 物品图集 -->
				<el-form-item label="物品其他图片" prop="li_imgs">
					<UploadManyImg v-model:imageUrl="lostItem.li_imgs" />
				</el-form-item>

				<!-- 丢失地点 -->
				<el-form-item label="丢失地点" prop="li_lostplace">
					<el-input v-model="lostItem.li_lostplace" placeholder="请输入具体丢失地点，例如：图书馆三楼自习室" />
				</el-form-item>

				<!-- 丢失时间 -->
				<el-form-item label="丢失时间" prop="li_losttime">
					<el-date-picker
						v-model="lostItem.li_losttime"
						type="datetime"
						placeholder="选择丢失时间"
						format="YYYY-MM-DD HH:mm"
						value-format="YYYY-MM-DD HH:mm"
						style="width: 100%"
					/>
				</el-form-item>

				<!-- 颜色特征 -->
				<el-form-item label="颜色特征" prop="li_color">
					<el-input v-model="lostItem.li_color" placeholder="例如：深蓝色、银灰色等" />
				</el-form-item>

				<!-- 品牌特征 -->
				<el-form-item label="品牌特征" prop="li_brand">
					<el-input v-model="lostItem.li_brand" placeholder="例如：Nike、华为、无品牌等" />
				</el-form-item>

				<!-- 特殊标记 -->
				<el-form-item label="特殊标记" prop="li_mark">
					<el-input
						v-model="lostItem.li_mark"
						type="textarea"
						:rows="3"
						placeholder="例如：包上有红色挂饰、屏幕有裂痕、钥匙扣为小熊造型等"
					/>
				</el-form-item>

				<!-- 联系方式 -->
				<el-form-item label="联系方式" prop="li_contact">
					<el-input v-model="lostItem.li_contact" placeholder="请填写有效联系方式（电话/微信等）" />
				</el-form-item>

				<!-- 提交按钮 -->
				<el-form-item>
					<el-button type="primary" native-type="submit" class="submit-btn" :loading="submitting"> 发布失物 </el-button>
				</el-form-item>
			</el-form>
		</div>
	</div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted, watch } from "vue";

import { request } from "@/http/index";
import { GlobalStore } from "@/stores";
import { useRoute, useRouter } from "vue-router";
import { ElMessage, ElMessageBox } from "element-plus";
import { convertImageToBase64 } from "../../../utils/util";
import axios from "axios";

// 阿里云DashScope配置
const DASHSCOPE_API_KEY = import.meta.env.VITE_DASHSCOPE_API_KEY
const DASHSCOPE_MODEL = import.meta.env.VITE_DASHSCOPE_MODEL

const router = useRouter();
const route = useRoute();
const globalStore = GlobalStore();

const userInfo = globalStore.userInfo;

// 分类数据
const categories = ref([]);

// 表单数据
const lostItem = reactive({
	li_categoryid: null,
	li_cover: "",
	li_imgs: [],
	li_color: "",
	li_brand: "",
	li_mark: "",
	li_lostplace: "",
	li_losttime: "",
	li_contact: "",
	li_status: 2, // 默认待审核
	li_aiextracted: 1, // 默认未提取
	iazli_title: "",
});

// 表单校验规则
const rules = {
	iazli_title: [{ required: true, message: "请输入物品名称", trigger: "blur" }],
	li_categoryid: [{ required: true, message: "请选择物品分类", trigger: "change" }],
	li_lostplace: [{ required: true, message: "请输入丢失地点", trigger: "blur" }],
	li_losttime: [{ required: true, message: "请选择丢失时间", trigger: "change" }],
	li_contact: [
		{ required: true, message: "请输入联系方式", trigger: "blur" },
		{ pattern: /^[\s\S]{3,50}$/, message: "联系方式需3-50个字符", trigger: "blur" },
	],
};

const lostItemFormRef = ref(null);
const submitting = ref(false);

// 获取物品分类
onMounted(async () => {
	const res = await request(
		"/itemcategory/index",
		{
			limit: 999,
		},
		"get"
	);
	categories.value = res.data;
});
const coverFile = ref(null);
const handleCoverFileChange = (file) => {
	coverFile.value = file;
};

const loading = ref(false);

// 图片压缩函数：把大图压缩到指定宽度和质量，减少请求体大小
function compressImage(file, maxWidth = 800, quality = 0.7) {
	return new Promise((resolve, reject) => {
		const img = new Image();
		img.onload = () => {
			const canvas = document.createElement('canvas');
			const ratio = Math.min(maxWidth / img.width, maxWidth / img.height, 1);
			canvas.width = img.width * ratio;
			canvas.height = img.height * ratio;
			const ctx = canvas.getContext('2d');
			ctx.drawImage(img, 0, 0, canvas.width, canvas.height);
			canvas.toBlob((blob) => {
				resolve(blob);
			}, 'image/jpeg', quality);
		};
		img.onerror = reject;
		img.src = URL.createObjectURL(file);
	});
}

watch(
	() => lostItem.li_cover,
	async (new1, old) => {
		if (!new1) return;

		loading.value = true;
		try {
			// 1. 先压缩图片，再转Base64
			const compressedFile = await compressImage(coverFile.value, 800, 0.7);
			const base64Data = await convertImageToBase64(compressedFile);

			// 2. 构造多模态请求
			const aiRequestData = [
				{
					role: "user",
					content: [
						{
							type: "image_url",
							image_url: {
								url: base64Data,
							},
						},
						{
							type: "text",
							text: `你是一个专业的图片特征分类描述专家：

                    分类列表（ID - 描述 -分类名称 ）：
                    ${JSON.stringify(categories.value)}

            请严格按照以下JSON格式返回识别结果：
{
  "category_id": "分类ID（从上面的列表中选取，必须是数字）",
  "li_color": "颜色特征",
  "li_brand": "品牌特征",
  "li_mark": "特殊标记"
  "iazli_title":"物品名称"
}

重要要求：
1. 只能从上述分类列表中选择一个最匹配的分类ID
2. 颜色特征如：红色,白色等 如果没有就返回无
3. 品牌特征如apple、nick等 如果没有就返回无
4. 特殊标记如：划痕、贴纸、刻字等 如果没有就返回无
5. 物品名称要根据图片实际的物品返回对应的名称如：手机、手表、电视
5. 确保返回的是有效的JSON格式，不要有任何其他文本`,
						},
					],
				},
			];

			// 3. 调用阿里云DashScope通义千问VL API（兼容OpenAI格式）
			// 注意：需设置 baseURL:"", 否则全局 /api 前缀会导致请求路径变成 /api/dashscope/... 而 404
			const response = await axios.post(
				"/dashscope/v1/chat/completions",
				{
					model: DASHSCOPE_MODEL,
					messages: aiRequestData,
				},
				{
					baseURL: "",
					headers: {
						"Authorization": `Bearer ${DASHSCOPE_API_KEY}`,
						"Content-Type": "application/json",
					},
					timeout: 30000,
				}
			);

			// 4. 解析OpenAI格式返回结果并填充表单
			const resultText = response.data.choices[0].message.content;
			const resultJson = JSON.parse(resultText.replace(/```json|```/g, '').trim());
			lostItem.li_categoryid = Number(resultJson.category_id);
			lostItem.li_color = resultJson.li_color;
			lostItem.li_brand = resultJson.li_brand;
			lostItem.li_mark = resultJson.li_mark;
			lostItem.iazli_title = resultJson.iazli_title;
		} catch (error) {
			console.error("AI识别请求失败:", error);
			ElMessage.warning("AI识别服务暂时不可用，请手动填写物品信息");
		} finally {
			loading.value = false;
		}
	}
);

// 提交表单
const handleSubmit = async () => {
	if (!lostItemFormRef.value) return;

	await lostItemFormRef.value.validate(async (valid) => {
		if (!valid) return;

		submitting.value = true;
		try {
			// 确保所有字段都已赋值
			const payload = {
				li_categoryid: lostItem.li_categoryid,
				li_cover: lostItem.li_cover,
				li_imgs: lostItem.li_imgs,
				li_color: lostItem.li_color,
				li_brand: lostItem.li_brand,
				li_mark: lostItem.li_mark,
				li_lostplace: lostItem.li_lostplace,
				li_losttime: lostItem.li_losttime,
				li_contact: lostItem.li_contact,
				li_status: lostItem.li_status,
				li_aiextracted: lostItem.li_aiextracted,
				iazli_title: lostItem.iazli_title,
			};

			const res = await request("/lostitem/store", payload, "post");

			ElMessage.success("发布成功");
			router.push({ path: "/user/mylost", query: undefined });
		} catch (error) {
			ElMessage.error("发布失败，请重试");
		} finally {
			submitting.value = false;
		}
	});
};
</script>

<style scoped>
.publish-container {
	display: flex;
	justify-content: center;
	align-items: flex-start;
	min-height: calc(100vh - 120px);
	padding: 40px 20px;
	background: linear-gradient(135deg, #f5f7fa 0%, #e4edf5 100%);
}

.publish-card {
	width: 100%;
	max-width: 800px;
	background: white;
	border-radius: 16px;
	box-shadow: 0 10px 30px rgba(0, 0, 0, 0.08);
	padding: 40px;
	margin-top: 20px;
}

.title {
	text-align: center;
	font-size: 28px;
	font-weight: 700;
	color: #2c3e50;
	margin-bottom: 32px;
	position: relative;
}

.title::after {
	content: "";
	display: block;
	width: 60px;
	height: 4px;
	background: linear-gradient(90deg, #409eff, #66b1ff);
	margin: 8px auto 0;
	border-radius: 2px;
}

.el-form-item {
	margin-bottom: 24px;
}

.el-form-item__label {
	font-weight: 600;
	color: #333;
	margin-bottom: 8px;
	font-size: 14px;
}

.submit-btn {
	width: 100%;
	height: 50px;
	font-size: 18px;
	font-weight: 600;
	letter-spacing: 1px;
	background: linear-gradient(90deg, #409eff, #66b1ff);
	border: none;
	border-radius: 12px;
	transition: all 0.3s ease;
}

.submit-btn:hover {
	transform: translateY(-2px);
	box-shadow: 0 6px 15px rgba(64, 158, 255, 0.4);
}

.submit-btn:active {
	transform: translateY(0);
}

/* 响应式优化 */
@media (max-width: 768px) {
	.publish-card {
		padding: 25px 20px;
	}

	.title {
		font-size: 24px;
	}
}
</style>
