package org.example;

import org.apache.hadoop.conf.Configuration;
import org.apache.hadoop.fs.FileSystem;
import org.apache.hadoop.fs.Path;
import org.apache.hadoop.io.LongWritable;
import org.apache.hadoop.io.NullWritable;
import org.apache.hadoop.io.Text;
import org.apache.hadoop.mapreduce.Job;
import org.apache.hadoop.mapreduce.Mapper;
import org.apache.hadoop.mapreduce.lib.input.FileInputFormat;
import org.apache.hadoop.mapreduce.lib.output.FileOutputFormat;

import java.io.IOException;
import java.net.URI;
import java.text.DecimalFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;

public class DataCleanMapReduce {

    static String in = "/user/hive/warehouse/ods.db/data.csv";
    static String out = "/user/hive/warehouse/dwd.db/dwd_bwcj_info";

    public static void main(String[] args) throws IOException, InterruptedException, ClassNotFoundException {

        System.setProperty("HADOOP_USER_NAME", "root");

        Configuration config = new Configuration();
        checkFileExist(config,new Path(out));

        Job job = Job.getInstance(config);

        job.setJarByClass(DataCleanMapReduce.class);
        job.setMapperClass(TextMapper.class);

        job.setOutputKeyClass(NullWritable.class);
        job.setOutputValueClass(Text.class);

        FileInputFormat.setInputPaths(job, new Path(in));
        FileOutputFormat.setOutputPath(job, new Path(out));

        job.waitForCompletion(true);
    }

    /**
     * 数据清洗的完整逻辑
     */
    public static class TextMapper extends Mapper<LongWritable, Text, NullWritable, Text> {

        @Override
        protected void map(LongWritable key, Text value, Mapper<LongWritable, Text, NullWritable, Text>.Context context) throws IOException, InterruptedException {

            if(key.get() == 0){
                return;
            }

            try {
                String lines = value.toString();
                String[] line = lines.split(",");

                /**
                 * 20231111,甘肃,张掖,甘州,张掖甘州国际**店,多肉葡萄,1723334*****936768,2023-11-11 21:37:34,堂食,155,1867.135741
                 */

                String day = line[0];
                String province = line[1];
                String city = line[2];
                String region = line[3];
                String store  = line[4];
                String product = line[5];
                String orderId = line[6];
                String orderDate = line[7];
                String category = line[8];
                String count = line[9];
                String price =  line[10];

                /**
                 * 过滤掉异常数据
                 */
                if(count.contains("-") || price.contains("-")){
                    return;
                }
                if(count.equals("0")){
                    return;
                }

                String dayOfWeek = getDayOfWeek(orderDate);
                String hourOfDay = getHourOfDay(orderDate);
                String formatPrice = formatPrice(price);

                String output = String.join(",", day, province, city, region, store,
                        product, orderId, orderDate,dayOfWeek,hourOfDay, category, count, formatPrice);

                context.write(NullWritable.get(), new Text(output));

            } catch (Exception e){
                e.printStackTrace();
            }
        }
    }

    /**
     * 提取时间字段中的日期
     */
    public static String getDayOfWeek(String orderDate) throws ParseException {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        Date date = sdf.parse(orderDate);

        Calendar calendar = Calendar.getInstance();
        calendar.setTime(date);

        /**
         * 结果是从1-7
         */
        int i = calendar.get(Calendar.DAY_OF_WEEK);

        /**
         * 结果是从0-6
         */
        String[] weekList = {"星期7","星期1","星期2","星期3","星期4","星期5","星期6"};

        return weekList[i-1];
    }

    /**
     * 获取到时间字段中的小时
     */
    public static String getHourOfDay(String orderDate) throws ParseException {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        Date date = sdf.parse(orderDate);

        Calendar calendar = Calendar.getInstance();
        calendar.setTime(date);

        int hour = calendar.get(Calendar.HOUR_OF_DAY);

        return hour+"";
    }

    /**
     * 校验金额的数据类型，以及格式化金额
     */
    public static String formatPrice(String price){
        double parseDouble = Double.parseDouble(price);
        DecimalFormat df = new DecimalFormat("#0.00");
        return df.format(parseDouble);
    }

    /**
     * 检查输出的目录是否存在
     */
    public static void checkFileExist(Configuration config, Path path) throws IOException {
        FileSystem fs = FileSystem.get(config);
        if(fs.exists(path)){
            fs.delete(path, true);
        }
        fs.close();
    }
}
