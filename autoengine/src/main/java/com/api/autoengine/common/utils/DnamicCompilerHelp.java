package com.api.autoengine.common.utils;

import javax.tools.JavaCompiler;
import javax.tools.JavaFileObject;
import javax.tools.StandardJavaFileManager;
import javax.tools.ToolProvider;
import java.io.StringWriter;
import java.lang.reflect.Method;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;


public class DnamicCompilerHelp {

    public String GetCompeleteClass(String SourceClassScript, Long Caseid) {
        String javaSrc =
                 "import com.api.autoengine.common.utils.MD5;" +
                 "import java.util.Date;" +
                 "import com.api.autoengine.common.utils.AES;" +
                "import com.api.autoengine.common.utils.Base64;" +
                "import com.api.autoengine.common.utils.DES;" +
                "import com.api.autoengine.common.utils.AutoMeter;" +
                "public class TestCasePreClass{" +
                "public String AutoMeterPreScriptFun() {" +
                "AutoMeter.caseid=new Long(" + Caseid + ");" +
                SourceClassScript +
                "}" +
                "}";
        return javaSrc;
    }

    public Object CallDynamicScript(String javaSrc) throws Exception {
        Map<String, byte[]> results = new HashMap<>();
        StringWriter stringWriter=new StringWriter();
        JavaCompiler compiler = ToolProvider.getSystemJavaCompiler();
        StandardJavaFileManager stdManager = compiler.getStandardFileManager(null, null, null);
        MemoryJavaFileManager manager = new MemoryJavaFileManager(stdManager);
        JavaFileObject javaFileObject = manager.makeStringSource("TestCasePreClass.java", javaSrc);
        JavaCompiler.CompilationTask task = compiler.getTask(stringWriter, manager, null, null, null, Arrays.asList(javaFileObject));
        if (task.call()) {
            results = manager.getClassBytes();
        }
        else
        {
            throw new Exception("脚本编译出错，请检查语法错误："+stringWriter);
        }
        MemoryClassLoader classLoader = new MemoryClassLoader(results);
        Class clazz = classLoader.loadClass("TestCasePreClass");
        Object object = clazz.newInstance();
        Method method = clazz.getMethod("AutoMeterPreScriptFun");
        Object Result= method.invoke(object);
        return Result;
    }

}
