<template>
	<div class="publish-found-container">
		<div class="publish-found-header">
			<h1>发布招领信息</h1>
			<p>请如实填写物品信息，帮助失主尽快找回</p>
		</div>

		<el-form
			ref="foundFormRef"
			:model="foundItem"
			:rules="rules"
			label-width="120px"
			class="publish-found-form"
			v-loading="loading"
			element-loading-text="AI解析中"
			:element-loading-spinner="svg"
			element-loading-svg-view-box="-10, -10, 50, 50"
		>
			<!-- 物品名称 -->
			<el-form-item label="物品名称" prop="kyufi_title">
				<el-input v-model="foundItem.kyufi_title" placeholder="请输入物品名称" />
			</el-form-item>

			<!-- 物品分类 -->
			<el-form-item label="物品分类" prop="fi_categoryid">
				<el-select v-model="foundItem.fi_categoryid" placeholder="请选择物品分类" style="width: 100%">
					<el-option v-for="category in categories" :key="category.id" :label="category.xfcic_name" :value="category.id" />
				</el-select>
			</el-form-item>

			<!-- 拾获地点 -->
			<el-form-item label="拾获地点" prop="fi_foundplace">
				<el-input v-model="foundItem.fi_foundplace" placeholder="请输入拾获地点" />
			</el-form-item>

			<!-- 拾获时间 -->
			<el-form-item label="拾获时间" prop="fi_foundtime">
				<el-date-picker
					v-model="foundItem.fi_foundtime"
					type="datetime"
					placeholder="选择拾获时间"
					format="YYYY-MM-DD HH:mm"
					value-format="YYYY-MM-DD HH:mm"
					style="width: 100%"
				/>
			</el-form-item>

			<!-- 联系方式 -->
			<el-form-item label="联系方式" prop="fi_contact">
				<el-input v-model="foundItem.fi_contact" placeholder="请输入联系方式（电话/微信等）" />
			</el-form-item>

			<!-- 物品图片（封面） -->
			<el-form-item label="物品封面图" prop="fi_cover">
				<UploadImg v-model:imageUrl="foundItem.fi_cover" @file-change="handleCoverFileChange" />
			</el-form-item>

			<!-- 物品图集 -->
			<el-form-item label="物品图集" prop="fi_imgs">
				<UploadManyImg v-model:imageUrl="foundItem.fi_imgs" />
			</el-form-item>

			<!-- 颜色特征 -->
			<el-form-item label="颜色特征" prop="fi_color">
				<el-input v-model="foundItem.fi_color" placeholder="例如：红色、银色等" />
			</el-form-item>

			<!-- 品牌特征 -->
			<el-form-item label="品牌特征" prop="fi_brand">
				<el-input v-model="foundItem.fi_brand" placeholder="例如：Apple、Nike等" />
			</el-form-item>

			<!-- 特殊标记 -->
			<el-form-item label="特殊标记" prop="fi_mark">
				<el-input v-model="foundItem.fi_mark" type="textarea" :rows="3" placeholder="例如：划痕、贴纸、刻字等" />
			</el-form-item>

			<!-- 状态（默认为待审核） -->
			<el-form-item label="状态" prop="fi_status">
				<el-select v-model="foundItem.fi_status" disabled style="width: 100%">
					<el-option label="待审核" :value="2" />
				</el-select>
			</el-form-item>

			<!-- AI提取开关（默认否） -->
			<el-form-item label="AI特征提取" prop="fi_aiextracted">
				<el-select v-model="foundItem.fi_aiextracted" disabled style="width: 100%">
					<el-option label="否" :value="1" />
				</el-select>
			</el-form-item>

			<!-- 提交按钮 -->
			<el-form-item>
				<el-button type="primary" size="large" @click="submitForm" :loading="submitting" class="submit-btn">
					发布招领信息
				</el-button>
			</el-form-item>
		</el-form>
	</div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted, watch } from "vue";

import { request } from "@/http/index";
import { GlobalStore } from "@/stores";
import { useRoute, useRouter } from "vue-router";
import { ElMessage, ElMessageBox } from "element-plus";
import axios from "axios";
import { convertImageToBase64 } from "../../../utils/util";

// 阿里云DashScope配置
const DASHSCOPE_API_KEY = import.meta.env.VITE_DASHSCOPE_API_KEY
const DASHSCOPE_MODEL = import.meta.env.VITE_DASHSCOPE_MODEL

const router = useRouter();
const route = useRoute();
const globalStore = GlobalStore();

const userInfo = globalStore.userInfo;

// 表单引用
const foundFormRef = ref(null);

// 分类数据
const categories = ref([]);

// 招领信息表单数据
const foundItem = reactive({
	kyufi_title: "",
	fi_categoryid: null,
	fi_foundplace: "",
	fi_foundtime: "",
	fi_contact: "",
	fi_cover: "",
	fi_imgs: [],
	fi_color: "",
	fi_brand: "",
	fi_mark: "",
	fi_status: 2, // 默认待审核
	fi_aiextracted: 1, // 默认未提取
});

// 表单校验规则
const rules = {
	kyufi_title: [{ required: true, message: "请输入物品名称", trigger: "blur" }],
	fi_categoryid: [{ required: true, message: "请选择物品分类", trigger: "change" }],
	fi_foundplace: [{ required: true, message: "请输入拾获地点", trigger: "blur" }],
	fi_foundtime: [{ required: true, message: "请选择拾获时间", trigger: "change" }],
	fi_contact: [{ required: true, message: "请输入联系方式", trigger: "blur" }],
};

// 提交状态
const submitting = ref(false);

const coverFile = ref(null);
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

const handleCoverFileChange = (file) => {
	coverFile.value = file;
};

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

// 提交表单
const submitForm = async () => {
	if (!foundFormRef.value) return;

	foundFormRef.value.validate(async (valid) => {
		if (!valid) return;

		submitting.value = true;
		try {
			const res = await request(
				"/founditem/store",
				{
					fi_categoryid: foundItem.fi_categoryid,
					fi_cover: foundItem.fi_cover,
					fi_imgs: foundItem.fi_imgs,
					fi_color: foundItem.fi_color,
					fi_brand: foundItem.fi_brand,
					fi_mark: foundItem.fi_mark,
					fi_foundplace: foundItem.fi_foundplace,
					fi_foundtime: foundItem.fi_foundtime,
					fi_contact: foundItem.fi_contact,
					fi_status: foundItem.fi_status,
					fi_aiextracted: foundItem.fi_aiextracted,
					kyufi_title: foundItem.kyufi_title,
				},
				"post"
			);

			ElMessage.success("招领信息发布成功");
			router.push({ path: "/user/myfound", query: undefined });
		} catch (error) {
			ElMessage.error("发布失败，请重试");
		} finally {
			submitting.value = false;
		}
	});
};



watch(
	() => foundItem.fi_cover,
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
  "fi_color": "颜色特征",
  "fi_brand": "品牌特征",
  "fi_mark": "特殊标记"
  "kyufi_title":"物品名称"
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
			foundItem.fi_categoryid = Number(resultJson.category_id);
			foundItem.fi_color = resultJson.fi_color;
			foundItem.fi_brand = resultJson.fi_brand;
			foundItem.fi_mark = resultJson.fi_mark;
			foundItem.kyufi_title = resultJson.kyufi_title;
		} catch (error) {
			console.error("AI识别请求失败:", error);
			ElMessage.warning("AI识别服务暂时不可用，请手动填写物品信息");
		} finally {
			loading.value = false;
		}
	}
);
</script>

<style scoped>
.publish-found-container {
	max-width: 800px;
	margin: 40px auto;
	padding: 30px;
	background: #ffffff;
	border-radius: 16px;
	box-shadow: 0 10px 30px rgba(0, 0, 0, 0.08);
}

.publish-found-header {
	text-align: center;
	margin-bottom: 32px;
}

.publish-found-header h1 {
	font-size: 28px;
	font-weight: 700;
	color: #1a1a1a;
	margin-bottom: 8px;
}

.publish-found-header p {
	color: #666;
	font-size: 16px;
}

.publish-found-form {
	padding: 0 20px;
}

.publish-found-form .el-form-item {
	margin-bottom: 24px;
}

.publish-found-form .el-form-item__label {
	font-weight: 600;
	color: #333;
}

.submit-btn {
	width: 100%;
	height: 50px;
	font-size: 18px;
	font-weight: 600;
	border-radius: 12px;
	background: linear-gradient(135deg, #409eff, #2d8cf0);
	border: none;
	transition: all 0.3s ease;
}

.submit-btn:hover {
	background: linear-gradient(135deg, #2d8cf0, #1e7ad3);
	transform: translateY(-2px);
	box-shadow: 0 6px 15px rgba(64, 158, 255, 0.3);
}

/* 上传组件样式优化 */
.publish-found-form .el-form-item__content {
	display: flex;
	align-items: flex-start;
}

/* 日期选择器宽度修复 */
.publish-found-form .el-date-editor {
	width: 100% !important;
}
</style>
