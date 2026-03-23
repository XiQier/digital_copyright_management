package com.qukuailian.drp.modules.contract.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.qukuailian.drp.common.auth.UserContext;
import com.qukuailian.drp.common.exception.BusinessException;
import com.qukuailian.drp.common.exception.ErrorCode;
import com.qukuailian.drp.modules.contract.entity.Contract;
import com.qukuailian.drp.modules.contract.mapper.ContractMapper;
import com.qukuailian.drp.modules.contract.service.ContractService;
import com.qukuailian.drp.modules.evidence.entity.EvidenceRecord;
import com.qukuailian.drp.modules.evidence.service.EvidenceService;
import com.qukuailian.drp.modules.trade.entity.TradeOrder;
import com.qukuailian.drp.modules.trade.entity.TradeOrderItem;
import com.qukuailian.drp.modules.trade.mapper.TradeOrderItemMapper;
import com.qukuailian.drp.modules.trade.mapper.TradeOrderMapper;
import com.qukuailian.drp.modules.work.entity.Work;
import com.qukuailian.drp.modules.work.mapper.WorkMapper;
import com.qukuailian.drp.modules.auth.entity.SysUser;
import com.qukuailian.drp.modules.auth.mapper.SysUserMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import jakarta.annotation.Resource;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.HashSet;
import java.util.UUID;
import java.util.stream.Collectors;

import com.itextpdf.io.font.PdfEncodings;
import com.itextpdf.kernel.font.PdfFont;
import com.itextpdf.kernel.font.PdfFontFactory;
import com.itextpdf.kernel.pdf.PdfDocument;
import com.itextpdf.kernel.pdf.PdfWriter;
import com.itextpdf.layout.Document;
import com.itextpdf.layout.element.Paragraph;
import com.itextpdf.layout.properties.TextAlignment;
/**
 * 合同服务实现。
 * 负责基于已支付订单生成合同、导出 PDF、记录签署以及最终上链存证。
 */
@Service
public class ContractServiceImpl extends ServiceImpl<ContractMapper, Contract> implements ContractService {

    @Resource
    private TradeOrderMapper orderMapper;

    @Resource
    private EvidenceService evidenceService;

    @Resource
    private TradeOrderItemMapper orderItemMapper;

    @Resource
    private WorkMapper workMapper;

    @Value("${file.upload-path}")
    private String uploadPath;

    @Resource
    private SysUserMapper userMapper;
    /**
     * 根据已支付订单生成合同。
     * 这里会聚合买卖双方、订单项、作品和授权信息，
     * 生成统一合同正文并落盘为 PDF 文件。
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Contract generateByPaidOrder(Long orderId) {
        // 幂等检查
        Contract existing = this.getOne(new LambdaQueryWrapper<Contract>()
                .eq(Contract::getOrderId, orderId));
        if (existing != null) {
            return existing;
        }

        // 校验订单状态
        TradeOrder order = orderMapper.selectById(orderId);
        if (order == null || !"PAID".equals(order.getStatus())) {
            throw new BusinessException(ErrorCode.OPERATION_ERROR, "订单未支付或不存在，无法生成合同");
        }

        // 生成合同基础数据
        Contract contract = new Contract();
        contract.setOrderId(orderId);
        contract.setContractNo("CON" + System.currentTimeMillis() + UUID.randomUUID().toString().substring(0, 8).toUpperCase());

        // 初始状态为DRAFT，需要双方签署
        contract.setStatus("DRAFT");
        contract.setBuyerSigned(false);
        contract.setCreatorSigned(false);
        contract.setCreatedAt(LocalDateTime.now());
        contract.setUpdatedAt(LocalDateTime.now());
        
        // 支付完成后立刻生成完整的合同正文和 PDF
        // 查询买家信息
        SysUser buyer = userMapper.selectById(order.getBuyerId());
        // 查询订单项和作品信息（取所有作品）
        List<TradeOrderItem> items = orderItemMapper.selectList(
                new LambdaQueryWrapper<TradeOrderItem>().eq(TradeOrderItem::getOrderId, orderId));
        if (items == null || items.isEmpty()) {
            throw new BusinessException(ErrorCode.OPERATION_ERROR, "订单项不存在，无法生成合同");
        }
        Work firstWork = workMapper.selectById(items.get(0).getWorkId());
        if (firstWork == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND_ERROR, "作品不存在，无法生成合同");
        }
        SysUser creator = userMapper.selectById(firstWork.getCreatorId());

        // 填充 buyerName / creatorName / content（合同正文），用于前端渲染和 PDF 生成
        populateContractViewFields(contract, order, buyer, creator, items);

        // 生成 PDF 文件与哈希
        generateContractPdf(contract, order, buyer, creator, items);

        this.save(contract);
        return contract;
    }
    /**
     * 查询当前用户相关的合同列表。
     * 无论当前用户扮演买家还是创作者，都可以通过这里拿到自己参与的合同。
     */
    @Override
    public List<Contract> listMyContracts() {
        Long userId = UserContext.getUserId();

        // 使用 Set 收集与当前用户相关的订单ID（既包括买家，也包括创作者）
        Set<Long> orderIds = new HashSet<>();

        // 1. 作为买家：查询当前用户作为买家的所有已支付订单
        List<TradeOrder> buyerOrders = orderMapper.selectList(new LambdaQueryWrapper<TradeOrder>()
                .eq(TradeOrder::getBuyerId, userId)
                .eq(TradeOrder::getStatus, "PAID"));
        if (buyerOrders != null && !buyerOrders.isEmpty()) {
            orderIds.addAll(
                    buyerOrders.stream()
                            .map(TradeOrder::getId)
                            .collect(Collectors.toSet())
            );
        }

        // 2. 作为创作者：查询当前用户创作的作品被购买后生成的合同
        // 2.1 找到当前用户创作的所有作品
        List<Work> myWorks = workMapper.selectList(new LambdaQueryWrapper<Work>()
                .eq(Work::getCreatorId, userId));
        if (myWorks != null && !myWorks.isEmpty()) {
            List<Long> workIds = myWorks.stream()
                    .map(Work::getId)
                    .collect(Collectors.toList());

            // 2.2 查询包含这些作品的所有订单项
            List<TradeOrderItem> items = orderItemMapper.selectList(new LambdaQueryWrapper<TradeOrderItem>()
                    .in(TradeOrderItem::getWorkId, workIds));
            if (items != null && !items.isEmpty()) {
                orderIds.addAll(
                        items.stream()
                                .map(TradeOrderItem::getOrderId)
                                .collect(Collectors.toSet())
                );
            }
        }

        if (orderIds.isEmpty()) {
            return java.util.Collections.emptyList();
        }

        // 统一根据 orderId 查询合同列表（一个订单只会生成一份合同）
        return this.list(new LambdaQueryWrapper<Contract>()
                .in(Contract::getOrderId, orderIds)
                .orderByDesc(Contract::getCreatedAt));
    }
    /**
     * 读取合同详情。
     * 除了返回合同主表数据外，还会补齐前端展示需要的关联信息和派生字段。
     */
    @Override
    public Contract getContractDetail(Long contractId) {
        Contract contract = this.getById(contractId);
        if (contract == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND_ERROR, "合同不存在");
        }
        TradeOrder order = orderMapper.selectById(contract.getOrderId());
        if (order == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND_ERROR, "订单不存在");
        }
        SysUser buyer = userMapper.selectById(order.getBuyerId());
        List<TradeOrderItem> items = orderItemMapper.selectList(
                new LambdaQueryWrapper<TradeOrderItem>().eq(TradeOrderItem::getOrderId, contract.getOrderId()));
        if (items == null || items.isEmpty()) {
            throw new BusinessException(ErrorCode.OPERATION_ERROR, "订单项不存在，无法获取合同详情");
        }
        Work firstWork = workMapper.selectById(items.get(0).getWorkId());
        if (firstWork == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND_ERROR, "作品不存在，无法获取合同详情");
        }
        SysUser creator = userMapper.selectById(firstWork.getCreatorId());

        populateContractViewFields(contract, order, buyer, creator, items);
        return contract;
    }
    /**
     * 读取合同 PDF 的二进制内容。
     * 下载接口可以直接把这个返回值写到响应流中。
     */
    @Override
    public byte[] getContractPdfBytes(Long contractId) {
        Contract contract = this.getById(contractId);
        if (contract == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND_ERROR, "合同不存在");
        }
        // 校验当前用户为买方或卖方
        Long userId = UserContext.getUserId();
        TradeOrder order = orderMapper.selectById(contract.getOrderId());
        if (order == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND_ERROR, "订单不存在");
        }
        if (order.getBuyerId().equals(userId)) {
            // 买方
        } else {
            List<TradeOrderItem> items = orderItemMapper.selectList(
                    new LambdaQueryWrapper<TradeOrderItem>().eq(TradeOrderItem::getOrderId, contract.getOrderId()));
            if (items == null || items.isEmpty()) {
                throw new BusinessException(ErrorCode.NO_AUTH_ERROR, "无权查看该合同");
            }
            Work firstWork = workMapper.selectById(items.get(0).getWorkId());
            if (firstWork == null || !firstWork.getCreatorId().equals(userId)) {
                throw new BusinessException(ErrorCode.NO_AUTH_ERROR, "无权查看该合同");
            }
        }
        String fullPath = uploadPath + File.separator + "contracts" + File.separator + contract.getContractNo() + ".pdf";
        File file = new File(fullPath);
        if (!file.exists() || !file.isFile()) {
            throw new BusinessException(ErrorCode.NOT_FOUND_ERROR, "合同 PDF 文件不存在");
        }
        try {
            return Files.readAllBytes(file.toPath());
        } catch (IOException e) {
            throw new BusinessException(ErrorCode.SYSTEM_ERROR, "读取合同 PDF 失败: " + e.getMessage());
        }
    }

    // 计算字符串的 SHA-256
    /**
     * 计算合同相关文本的 SHA-256 摘要。
     * 该摘要常用作合同正文或文件内容的防篡改指纹。
     */
    private String calculateSHA256(String data) {
        return calculateSHA256(data.getBytes(StandardCharsets.UTF_8));
    }

    // 计算二进制数据的 SHA-256（用于 PDF 文件哈希）
    private String calculateSHA256(byte[] data) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(data);
            StringBuilder hexString = new StringBuilder();
            for (byte b : hash) {
                String hex = Integer.toHexString(0xff & b);
                if (hex.length() == 1) hexString.append('0');
                hexString.append(hex);
            }
            return hexString.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new BusinessException(ErrorCode.SYSTEM_ERROR, "SHA-256算法初始化失败");
        }
    }
    /**
     * 记录一次合同签署。
     * 签署完成后会根据签署方身份更新合同状态，
     * 并在双方都签完时把合同推进到可上链的最终状态。
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Contract signContract(Long contractId, String signAs) {
        Long userId = UserContext.getUserId();
        Contract contract = this.getById(contractId);
        if (contract == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND_ERROR, "合同不存在");
        }

        // 获取订单信息
        TradeOrder order = orderMapper.selectById(contract.getOrderId());
        if (order == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND_ERROR, "订单不存在");
        }

        // 验证签署人身份
        if ("BUYER".equals(signAs)) {
            if (!order.getBuyerId().equals(userId)) {
                throw new BusinessException(ErrorCode.NO_AUTH_ERROR, "只有买家可以签署");
            }
            if (Boolean.TRUE.equals(contract.getBuyerSigned())) {
                throw new BusinessException(ErrorCode.OPERATION_ERROR, "买家已签署");
            }
            contract.setBuyerSigned(true);
            contract.setBuyerSignedAt(LocalDateTime.now());
        } else if ("CREATOR".equals(signAs)) {
            // 获取订单中的作品，找到创作者
            List<TradeOrderItem> items = orderItemMapper.selectList(new LambdaQueryWrapper<TradeOrderItem>()
                    .eq(TradeOrderItem::getOrderId, contract.getOrderId()));
            if (items.isEmpty()) {
                throw new BusinessException(ErrorCode.OPERATION_ERROR, "订单项不存在");
            }
            // 取第一个作品的创作者
            Work work = workMapper.selectById(items.get(0).getWorkId());
            if (work == null) {
                throw new BusinessException(ErrorCode.NOT_FOUND_ERROR, "作品不存在");
            }
            Long creatorId = work.getCreatorId();
            if (!userId.equals(creatorId)) {
                throw new BusinessException(ErrorCode.NO_AUTH_ERROR, "只有创作者可以签署");
            }
            if (Boolean.TRUE.equals(contract.getCreatorSigned())) {
                throw new BusinessException(ErrorCode.OPERATION_ERROR, "创作者已签署");
            }
            contract.setCreatorSigned(true);
            contract.setCreatorSignedAt(LocalDateTime.now());
        } else {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "无效的签署角色: " + signAs);
        }

        // 检查是否双方都已签署
        if (Boolean.TRUE.equals(contract.getBuyerSigned()) && Boolean.TRUE.equals(contract.getCreatorSigned())) {
            contract.setStatus("SIGNED");
        }

        contract.setUpdatedAt(LocalDateTime.now());
        this.updateById(contract);

        return contract;
    }
    /**
     * 为 PDF 渲染提供中文字体。
     * 如果没有这一步，合同导出的中文内容很容易出现乱码。
     */
    private PdfFont getChineseFont() {
        String[] fontPaths = {
                // 优先尝试常见中文字体
                "C:/Windows/Fonts/msyh.ttc",                      // 微软雅黑
                "C:/Windows/Fonts/simsun.ttc",                    // 宋体
                "C:/Windows/Fonts/simhei.ttf",                    // 黑体
                "/usr/share/fonts/truetype/wqy/wqy-microhei.ttc", // 文泉驿微米黑（Linux 常见）
                "/usr/share/fonts/opentype/noto/NotoSansCJK-Regular.ttc"
        };

        for (String path : fontPaths) {
            File f = new File(path);
            if (!f.exists()) {
                continue;
            }
            try {
                String fontArg = path;
                // 对 .ttc 使用集合索引 0（iText 需要 "xxx.ttc,0" 这种形式）
                if (path.toLowerCase().endsWith(".ttc")) {
                    fontArg = path + ",0";
                }
                return PdfFontFactory.createFont(
                        fontArg,
                        PdfEncodings.IDENTITY_H,
                        PdfFontFactory.EmbeddingStrategy.PREFER_EMBEDDED
                );
            } catch (Exception ignored) {
                // 单个字体加载失败时忽略，继续尝试下一个
            }
        }

        try {
            // 回退到 iText 默认字体（可能不完全支持中文，但至少不阻塞合同生成）
            return PdfFontFactory.createFont();
        } catch (IOException e) {
            throw new BusinessException(ErrorCode.SYSTEM_ERROR, "无法加载中文字体，请在系统中安装 SimSun 或 Microsoft YaHei");
        }
    }

    /**
     * 生成合同 PDF 文件（使用 PdfDocument + Document API 直接写入，确保中文正确显示）
     */
    private void generateContractPdf(Contract contract,
                                     TradeOrder order,
                                     SysUser buyer,
                                     SysUser creator,
                                     List<TradeOrderItem> orderItems) {
        populateContractViewFields(contract, order, buyer, creator, orderItems);

        try {
            List<String> lines = buildContractContentLines(order, orderItems);
            PdfFont font = getChineseFont();

            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            PdfWriter writer = new PdfWriter(baos);
            PdfDocument pdfDoc = new PdfDocument(writer);
            Document doc = new Document(pdfDoc);

            doc.setFont(font);
            doc.setFontSize(14);

            // 标题
            doc.add(new Paragraph("数字版权授权合同").setFontSize(24).setTextAlignment(TextAlignment.CENTER).setMarginBottom(30));

            // 合同编号、甲方、乙方
            doc.add(new Paragraph("合同编号：" + (contract.getContractNo() != null ? contract.getContractNo() : "")));
            doc.add(new Paragraph("甲方（创作者）：" + (contract.getCreatorName() != null ? contract.getCreatorName() : "")));
            doc.add(new Paragraph("乙方（购买方）：" + (contract.getBuyerName() != null ? contract.getBuyerName() : "")));
            doc.add(new Paragraph(""));

            // 正文内容
            for (String line : lines) {
                if (line == null) continue;
                if (line.trim().isEmpty()) {
                    doc.add(new Paragraph(""));
                } else {
                    doc.add(new Paragraph(line));
                }
            }

            doc.close();
            byte[] pdfBytes = baos.toByteArray();

            String relativePath = "/uploads/contracts/" + contract.getContractNo() + ".pdf";
            String fullPath = uploadPath + "/contracts/" + contract.getContractNo() + ".pdf";
            File pdfFile = new File(fullPath);
            if (!pdfFile.getParentFile().exists()) {
                pdfFile.getParentFile().mkdirs();
            }
            Files.write(Paths.get(fullPath), pdfBytes);

            contract.setPdfUrl(relativePath);
            contract.setFileHashSha256(calculateSHA256(pdfBytes));
        } catch (IOException e) {
            throw new BusinessException(ErrorCode.SYSTEM_ERROR, "合同 PDF 生成失败: " + e.getMessage());
        }
    }

    /**
     * 构建合同正文行（订单信息、作品、授权条款），供前端展示与 PDF 生成共用，确保内容一致
     */
    private List<String> buildContractContentLines(TradeOrder order,
                                                   List<TradeOrderItem> orderItems) {
        List<String> lines = new ArrayList<>();
        // 订单关键信息
        if (order != null) {
            if (order.getOrderNo() != null) {
                lines.add("关联订单号：" + order.getOrderNo());
            }
            if (order.getTotalAmount() != null) {
                lines.add("订单金额：¥" + order.getTotalAmount());
            }
            if (order.getPaidAt() != null) {
                String paidAtStr = order.getPaidAt().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"));
                lines.add("支付时间：" + paidAtStr);
            }
        }
        // 作品与价格概览
        if (orderItems != null && !orderItems.isEmpty()) {
            StringBuilder worksLine = new StringBuilder("交易作品：");
            for (int i = 0; i < orderItems.size(); i++) {
                TradeOrderItem item = orderItems.get(i);
                Work work = workMapper.selectById(item.getWorkId());
                if (work == null) continue;
                if (i > 0) worksLine.append("；");
                worksLine.append(work.getTitle() != null ? work.getTitle() : "未知作品");
                String price = item.getPrice() != null ? item.getPrice().toString()
                        : (work.getPriceAmount() != null ? work.getPriceAmount().toString() : "0.00");
                worksLine.append("（¥").append(price).append("）");
            }
            lines.add(worksLine.toString());
        }
        // 授权条款
        lines.add("");
        lines.add("一、授权内容及范围：根据乙方购买的授权令牌，甲方授予乙方非独占性、不可转让的使用权。");
        lines.add("二、授权期限：自合同签署之日起，以授权令牌有效期为准。");
        lines.add("三、违约责任：任何一方违反本合同约定，应承担相应违约责任。");
        return lines;
    }

    /**
     * 填充合同展示字段：甲乙方姓名 + 合同正文（与前端渲染、PDF 完全一致）
     */
    private void populateContractViewFields(Contract contract,
                                            TradeOrder order,
                                            SysUser buyer,
                                            SysUser creator,
                                            List<TradeOrderItem> orderItems) {
        String buyerName = (buyer != null && buyer.getRealName() != null && !buyer.getRealName().isEmpty())
                ? buyer.getRealName()
                : (buyer != null ? buyer.getUsername() : "买方");
        String creatorName = (creator != null && creator.getRealName() != null && !creator.getRealName().isEmpty())
                ? creator.getRealName()
                : (creator != null ? creator.getUsername() : "卖方");

        contract.setBuyerName(buyerName);
        contract.setCreatorName(creatorName);

        List<String> lines = buildContractContentLines(order, orderItems);
        contract.setContent(String.join("\n", lines));
    }
    /**
     * 对合同文本做 HTML 转义。
     * 这样在把正文转成 HTML / PDF 时，不会因为特殊字符破坏页面结构。
     */
    private String escapeHtml(String text) {
        if (text == null) return "";
        return text.replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;")
                .replace("'", "&#39;");
    }
    /**
     * 把已签署完成的合同送去上链存证。
     * 这里不直接自己操作区块链，而是委托 EvidenceService 生成统一存证记录。
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public EvidenceRecord onChainContract(Long contractId) {
        Contract contract = this.getById(contractId);
        if (contract == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND_ERROR, "合同不存在");
        }
        if (!"SIGNED".equals(contract.getStatus())) {
            throw new BusinessException(ErrorCode.OPERATION_ERROR, "合同未签署完成，无法上链");
        }

        // 幂等检查与上链逻辑委托给 EvidenceService，返回存证记录
        return evidenceService.onChain("CONTRACT", contract.getId(), contract.getFileHashSha256());
    }
}
