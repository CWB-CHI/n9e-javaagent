//package com.ccc.n9e.collector;
//
//import cn.hutool.system.oshi.CpuInfo;
//import cn.hutool.system.oshi.OshiUtil;
//import oshi.SystemInfo;
//import oshi.hardware.*;
//
//import java.io.File;
//import java.lang.management.ManagementFactory;
//import java.lang.management.OperatingSystemMXBean;
//import java.lang.reflect.Method;
//import java.text.DecimalFormat;
//import java.util.List;
//import java.util.Map;
//
//public class OsInfoMetricCollector {
////    public static Map<String, Object> collect() {
////
////    }
//
//    public static void main(String[] args) {
//        // 系统信息类
//        SystemInfo systemInfo = new SystemInfo();
//        // 获取硬件信息
//        HardwareAbstractionLayer hardware = systemInfo.getHardware();
//        // CPU信息
//        CentralProcessor centralProcessor = hardware.getProcessor();
//        // 获取CPU名称
//        String name = centralProcessor.getProcessorIdentifier().getName();
//        // 获取CPU核心数
//        int physicalProcessorCount = centralProcessor.getPhysicalProcessorCount();
//        // 获取当前CPU每个核心的频率
//        long[] currentFreq = centralProcessor.getCurrentFreq();
//        System.out.println("CPU名称：" + name);
//        System.out.println("CPU核心数：" + physicalProcessorCount);
//        // 内存信息
//        GlobalMemory memory = hardware.getMemory();
//        // 内存总大小
//        long totalOfG = memory.getTotal() / 1024 / 1024 / 1024;
//        // 可用大小
//        long availableOfG = memory.getAvailable() / 1024 / 1024 / 1024;
//        System.out.println("内存总大小：" + totalOfG + "G");
//        System.out.println("内存可用大小：" + availableOfG + "G");
//        // 磁盘信息
//        List<HWDiskStore> diskStores = hardware.getDiskStores();
//        // 获取磁盘总大小
//        long total = diskStores.stream().mapToLong(HWDiskStore::getSize).sum();
//        System.out.println("磁盘总大小：" + total / 1024 / 1024 / 1024 + "G");
//        // 系统运行时间
//        long uptimeInSeconds = systemInfo.getOperatingSystem().getSystemUptime();
//        System.out.println("系统运行时间：" + uptimeInSeconds / 3600 + "小时");
//
//
//
//        CpuInfo cpuInfo = OshiUtil.getCpuInfo();
//        System.out.println(cpuInfo.getCpuNum());
//        double free = cpuInfo.getFree();
//        DecimalFormat format = new DecimalFormat("#.00");
//        System.out.println("cpu利用率：" + Double.parseDouble(format.format(100.0D - free)));
//
//
//        GlobalMemory memory2 = OshiUtil.getMemory();
//        System.out.println("内存总量：" + memory2.getTotal() / 1024 / 1024);
//        System.out.println("已用内存：" + memory2.getAvailable() / 1024 / 1024);
//
//
//        File win = new File("/");
//        if (win.exists()) {
//            long total2 = win.getTotalSpace();
//            long freeSpace = win.getFreeSpace();
//            System.out.println("磁盘总量：" + total2 / 1024 / 1024 / 1024);
//            System.out.println("磁盘剩余总量：" + freeSpace / 1024 / 1024 / 1024);
//            System.out.println("磁盘已用总量：" + (total2 - freeSpace) / 1024 / 1024 / 1024);
//        }
//
//        List<PhysicalMemory> physicalMemory = memory2.getPhysicalMemory();
//        VirtualMemory virtualMemory = memory2.getVirtualMemory();
//    }
//
//}
