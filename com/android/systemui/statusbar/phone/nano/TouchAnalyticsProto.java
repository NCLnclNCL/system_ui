package com.android.systemui.statusbar.phone.nano;

import com.google.protobuf.AbstractMessageLite;
import com.google.protobuf.AbstractParser;
import com.google.protobuf.ByteString;
import com.google.protobuf.CodedInputStream;
import com.google.protobuf.CodedOutputStream;
import com.google.protobuf.Descriptors;
import com.google.protobuf.ExtensionRegistry;
import com.google.protobuf.ExtensionRegistryLite;
import com.google.protobuf.GeneratedMessageV3;
import com.google.protobuf.Internal;
import com.google.protobuf.InvalidProtocolBufferException;
import com.google.protobuf.Message;
import com.google.protobuf.MessageOrBuilder;
import com.google.protobuf.Parser;
import com.google.protobuf.ProtocolMessageEnum;
import com.google.protobuf.RepeatedFieldBuilderV3;
import com.google.protobuf.SingleFieldBuilderV3;
import com.google.protobuf.UnknownFieldSet;
import java.io.IOException;
import java.io.InputStream;
import java.nio.ByteBuffer;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/* JADX INFO: loaded from: classes2.dex */
public final class TouchAnalyticsProto {
    private static Descriptors.FileDescriptor descriptor;
    private static final Descriptors.Descriptor internal_static_systemui_Session_PhoneEvent_descriptor;
    private static final GeneratedMessageV3.FieldAccessorTable internal_static_systemui_Session_PhoneEvent_fieldAccessorTable;
    private static final Descriptors.Descriptor internal_static_systemui_Session_SensorEvent_descriptor;
    private static final GeneratedMessageV3.FieldAccessorTable internal_static_systemui_Session_SensorEvent_fieldAccessorTable;
    private static final Descriptors.Descriptor internal_static_systemui_Session_TouchEvent_BoundingBox_descriptor;
    private static final GeneratedMessageV3.FieldAccessorTable internal_static_systemui_Session_TouchEvent_BoundingBox_fieldAccessorTable;
    private static final Descriptors.Descriptor internal_static_systemui_Session_TouchEvent_Pointer_descriptor;
    private static final GeneratedMessageV3.FieldAccessorTable internal_static_systemui_Session_TouchEvent_Pointer_fieldAccessorTable;
    private static final Descriptors.Descriptor internal_static_systemui_Session_TouchEvent_descriptor;
    private static final GeneratedMessageV3.FieldAccessorTable internal_static_systemui_Session_TouchEvent_fieldAccessorTable;
    private static final Descriptors.Descriptor internal_static_systemui_Session_descriptor;
    private static final GeneratedMessageV3.FieldAccessorTable internal_static_systemui_Session_fieldAccessorTable;

    public interface SessionOrBuilder extends MessageOrBuilder {
        String getBuild();

        ByteString getBuildBytes();

        String getDeviceId();

        ByteString getDeviceIdBytes();

        long getDurationMillis();

        Session.PhoneEvent getPhoneEvents(int i);

        int getPhoneEventsCount();

        List<Session.PhoneEvent> getPhoneEventsList();

        Session.PhoneEventOrBuilder getPhoneEventsOrBuilder(int i);

        List<? extends Session.PhoneEventOrBuilder> getPhoneEventsOrBuilderList();

        Session.Result getResult();

        Session.SensorEvent getSensorEvents(int i);

        int getSensorEventsCount();

        List<Session.SensorEvent> getSensorEventsList();

        Session.SensorEventOrBuilder getSensorEventsOrBuilder(int i);

        List<? extends Session.SensorEventOrBuilder> getSensorEventsOrBuilderList();

        long getStartTimestampMillis();

        int getTouchAreaHeight();

        int getTouchAreaWidth();

        Session.TouchEvent getTouchEvents(int i);

        int getTouchEventsCount();

        List<Session.TouchEvent> getTouchEventsList();

        Session.TouchEventOrBuilder getTouchEventsOrBuilder(int i);

        List<? extends Session.TouchEventOrBuilder> getTouchEventsOrBuilderList();

        Session.Type getType();

        boolean hasBuild();

        boolean hasDeviceId();

        boolean hasDurationMillis();

        boolean hasResult();

        boolean hasStartTimestampMillis();

        boolean hasTouchAreaHeight();

        boolean hasTouchAreaWidth();

        boolean hasType();
    }

    public static void registerAllExtensions(ExtensionRegistryLite extensionRegistryLite) {
    }

    static {
        Descriptors.FileDescriptor.internalBuildGeneratedFileFrom(new String[]{"\n\u0015touch_analytics.proto\u0012\bsystemui\"â\u0011\n\u0007Session\u0012\u001c\n\u0014startTimestampMillis\u0018\u0001 \u0001(\u0004\u0012\u0016\n\u000edurationMillis\u0018\u0002 \u0001(\u0004\u0012\r\n\u0005build\u0018\u0003 \u0001(\t\u0012(\n\u0006result\u0018\u0004 \u0001(\u000e2\u0018.systemui.Session.Result\u00121\n\u000btouchEvents\u0018\u0005 \u0003(\u000b2\u001c.systemui.Session.TouchEvent\u00123\n\fsensorEvents\u0018\u0006 \u0003(\u000b2\u001d.systemui.Session.SensorEvent\u0012\u0016\n\u000etouchAreaWidth\u0018\t \u0001(\u0005\u0012\u0017\n\u000ftouchAreaHeight\u0018\n \u0001(\u0005\u0012$\n\u0004type\u0018\u000b \u0001(\u000e2\u0016.systemui.Session.Type\u00121\n\u000bphoneEvents\u0018\f \u0003(\u000b2\u001c.systemui.Session.PhoneEvent\u0012\u0011\n\tdevice_id\u0018\r \u0001(\t\u001aÄ\u0004\n\nTouchEvent\u0012\u0017\n\u000ftimeOffsetNanos\u0018\u0001 \u0001(\u0004\u00123\n\u0006action\u0018\u0002 \u0001(\u000e2#.systemui.Session.TouchEvent.Action\u0012\u0013\n\u000bactionIndex\u0018\u0003 \u0001(\u0005\u00126\n\bpointers\u0018\u0004 \u0003(\u000b2$.systemui.Session.TouchEvent.Pointer\u0012\u0018\n\u0010removed_redacted\u0018\u0005 \u0001(\b\u0012E\n\u0013removed_boundingBox\u0018\u0006 \u0001(\u000b2(.systemui.Session.TouchEvent.BoundingBox\u001a,\n\u000bBoundingBox\u0012\r\n\u0005width\u0018\u0001 \u0001(\u0002\u0012\u000e\n\u0006height\u0018\u0002 \u0001(\u0002\u001aª\u0001\n\u0007Pointer\u0012\t\n\u0001x\u0018\u0001 \u0001(\u0002\u0012\t\n\u0001y\u0018\u0002 \u0001(\u0002\u0012\f\n\u0004size\u0018\u0003 \u0001(\u0002\u0012\u0010\n\bpressure\u0018\u0004 \u0001(\u0002\u0012\n\n\u0002id\u0018\u0005 \u0001(\u0005\u0012\u0016\n\u000eremoved_length\u0018\u0006 \u0001(\u0002\u0012E\n\u0013removed_boundingBox\u0018\u0007 \u0001(\u000b2(.systemui.Session.TouchEvent.BoundingBox\"_\n\u0006Action\u0012\b\n\u0004DOWN\u0010\u0000\u0012\u0006\n\u0002UP\u0010\u0001\u0012\b\n\u0004MOVE\u0010\u0002\u0012\n\n\u0006CANCEL\u0010\u0003\u0012\u000b\n\u0007OUTSIDE\u0010\u0004\u0012\u0010\n\fPOINTER_DOWN\u0010\u0005\u0012\u000e\n\nPOINTER_UP\u0010\u0006\u001aÕ\u0001\n\u000bSensorEvent\u00120\n\u0004type\u0018\u0001 \u0001(\u000e2\".systemui.Session.SensorEvent.Type\u0012\u0017\n\u000ftimeOffsetNanos\u0018\u0002 \u0001(\u0004\u0012\u000f\n\u0007zvalues\u0018\u0003 \u0003(\u0002\u0012\u0011\n\ttimestamp\u0018\u0004 \u0001(\u0004\"W\n\u0004Type\u0012\u0011\n\rACCELEROMETER\u0010\u0001\u0012\r\n\tGYROSCOPE\u0010\u0004\u0012\t\n\u0005LIGHT\u0010\u0005\u0012\r\n\tPROXIMITY\u0010\b\u0012\u0013\n\u000fROTATION_VECTOR\u0010\u000b\u001a²\u0007\n\nPhoneEvent\u0012/\n\u0004type\u0018\u0001 \u0001(\u000e2!.systemui.Session.PhoneEvent.Type\u0012\u0017\n\u000ftimeOffsetNanos\u0018\u0002 \u0001(\u0004\"Ù\u0006\n\u0004Type\u0012\u0010\n\fON_SCREEN_ON\u0010\u0000\u0012\u001b\n\u0017ON_SCREEN_ON_FROM_TOUCH\u0010\u0001\u0012\u0011\n\rON_SCREEN_OFF\u0010\u0002\u0012\u0018\n\u0014ON_SUCCESSFUL_UNLOCK\u0010\u0003\u0012\u0014\n\u0010ON_BOUNCER_SHOWN\u0010\u0004\u0012\u0015\n\u0011ON_BOUNCER_HIDDEN\u0010\u0005\u0012\u000e\n\nON_QS_DOWN\u0010\u0006\u0012\u0018\n\u0014SET_QS_EXPANDED_TRUE\u0010\u0007\u0012\u0019\n\u0015SET_QS_EXPANDED_FALSE\u0010\b\u0012\u0017\n\u0013ON_TRACKING_STARTED\u0010\t\u0012\u0017\n\u0013ON_TRACKING_STOPPED\u0010\n\u0012\u001a\n\u0016ON_NOTIFICATION_ACTIVE\u0010\u000b\u0012\u001c\n\u0018ON_NOTIFICATION_INACTIVE\u0010\f\u0012\u001e\n\u001aON_NOTIFICATION_DOUBLE_TAP\u0010\r\u0012\u001d\n\u0019SET_NOTIFICATION_EXPANDED\u0010\u000e\u0012\u001f\n\u001bRESET_NOTIFICATION_EXPANDED\u0010\u000f\u0012'\n#ON_NOTIFICATION_START_DRAGGING_DOWN\u0010\u0010\u0012&\n\"ON_NOTIFICATION_STOP_DRAGGING_DOWN\u0010\u0011\u0012\u001d\n\u0019ON_NOTIFICATION_DISMISSED\u0010\u0012\u0012$\n ON_NOTIFICATION_START_DISMISSING\u0010\u0013\u0012#\n\u001fON_NOTIFICATION_STOP_DISMISSING\u0010\u0014\u0012'\n#ON_RIGHT_AFFORDANCE_SWIPING_STARTED\u0010\u0015\u0012&\n\"ON_LEFT_AFFORDANCE_SWIPING_STARTED\u0010\u0016\u0012!\n\u001dON_AFFORDANCE_SWIPING_ABORTED\u0010\u0017\u0012\u0010\n\fON_CAMERA_ON\u0010\u0018\u0012\u0019\n\u0015ON_LEFT_AFFORDANCE_ON\u0010\u0019\u0012\u001a\n\u0016ON_UNLOCK_HINT_STARTED\u0010\u001a\u0012\u001a\n\u0016ON_CAMERA_HINT_STARTED\u0010\u001b\u0012#\n\u001fON_LEFT_AFFORDANCE_HINT_STARTED\u0010\u001c\"/\n\u0006Result\u0012\u000b\n\u0007FAILURE\u0010\u0000\u0012\u000b\n\u0007SUCCESS\u0010\u0001\u0012\u000b\n\u0007UNKNOWN\u0010\u0002\"^\n\u0004Type\u0012\u000e\n\nRESERVED_1\u0010\u0000\u0012\u000e\n\nRESERVED_2\u0010\u0001\u0012\u0011\n\rRANDOM_WAKEUP\u0010\u0002\u0012\b\n\u0004REAL\u0010\u0003\u0012\u0019\n\u0015REJECTED_TOUCH_REPORT\u0010\u0004B@\n)com.android.systemui.statusbar.phone.nanoB\u0013TouchAnalyticsProto"}, new Descriptors.FileDescriptor[0], new Descriptors.FileDescriptor.InternalDescriptorAssigner() { // from class: com.android.systemui.statusbar.phone.nano.TouchAnalyticsProto.1
            @Override // com.google.protobuf.Descriptors.FileDescriptor.InternalDescriptorAssigner
            public ExtensionRegistry assignDescriptors(Descriptors.FileDescriptor fileDescriptor) {
                Descriptors.FileDescriptor unused = TouchAnalyticsProto.descriptor = fileDescriptor;
                return null;
            }
        });
        internal_static_systemui_Session_descriptor = getDescriptor().getMessageTypes().get(0);
        internal_static_systemui_Session_fieldAccessorTable = new GeneratedMessageV3.FieldAccessorTable(internal_static_systemui_Session_descriptor, new String[]{"StartTimestampMillis", "DurationMillis", "Build", "Result", "TouchEvents", "SensorEvents", "TouchAreaWidth", "TouchAreaHeight", "Type", "PhoneEvents", "DeviceId"});
        internal_static_systemui_Session_TouchEvent_descriptor = internal_static_systemui_Session_descriptor.getNestedTypes().get(0);
        internal_static_systemui_Session_TouchEvent_fieldAccessorTable = new GeneratedMessageV3.FieldAccessorTable(internal_static_systemui_Session_TouchEvent_descriptor, new String[]{"TimeOffsetNanos", "Action", "ActionIndex", "Pointers", "RemovedRedacted", "RemovedBoundingBox"});
        internal_static_systemui_Session_TouchEvent_BoundingBox_descriptor = internal_static_systemui_Session_TouchEvent_descriptor.getNestedTypes().get(0);
        internal_static_systemui_Session_TouchEvent_BoundingBox_fieldAccessorTable = new GeneratedMessageV3.FieldAccessorTable(internal_static_systemui_Session_TouchEvent_BoundingBox_descriptor, new String[]{"Width", "Height"});
        internal_static_systemui_Session_TouchEvent_Pointer_descriptor = internal_static_systemui_Session_TouchEvent_descriptor.getNestedTypes().get(1);
        internal_static_systemui_Session_TouchEvent_Pointer_fieldAccessorTable = new GeneratedMessageV3.FieldAccessorTable(internal_static_systemui_Session_TouchEvent_Pointer_descriptor, new String[]{"X", "Y", "Size", "Pressure", "Id", "RemovedLength", "RemovedBoundingBox"});
        internal_static_systemui_Session_SensorEvent_descriptor = internal_static_systemui_Session_descriptor.getNestedTypes().get(1);
        internal_static_systemui_Session_SensorEvent_fieldAccessorTable = new GeneratedMessageV3.FieldAccessorTable(internal_static_systemui_Session_SensorEvent_descriptor, new String[]{"Type", "TimeOffsetNanos", "Zvalues", "Timestamp"});
        internal_static_systemui_Session_PhoneEvent_descriptor = internal_static_systemui_Session_descriptor.getNestedTypes().get(2);
        internal_static_systemui_Session_PhoneEvent_fieldAccessorTable = new GeneratedMessageV3.FieldAccessorTable(internal_static_systemui_Session_PhoneEvent_descriptor, new String[]{"Type", "TimeOffsetNanos"});
    }

    private TouchAnalyticsProto() {
    }

    public static void registerAllExtensions(ExtensionRegistry extensionRegistry) {
        registerAllExtensions((ExtensionRegistryLite) extensionRegistry);
    }

    public static Descriptors.FileDescriptor getDescriptor() {
        return descriptor;
    }

    public static final class Session extends GeneratedMessageV3 implements SessionOrBuilder {
        public static final int BUILD_FIELD_NUMBER = 3;
        public static final int DEVICE_ID_FIELD_NUMBER = 13;
        public static final int DURATIONMILLIS_FIELD_NUMBER = 2;
        public static final int PHONEEVENTS_FIELD_NUMBER = 12;
        public static final int RESULT_FIELD_NUMBER = 4;
        public static final int SENSOREVENTS_FIELD_NUMBER = 6;
        public static final int STARTTIMESTAMPMILLIS_FIELD_NUMBER = 1;
        public static final int TOUCHAREAHEIGHT_FIELD_NUMBER = 10;
        public static final int TOUCHAREAWIDTH_FIELD_NUMBER = 9;
        public static final int TOUCHEVENTS_FIELD_NUMBER = 5;
        public static final int TYPE_FIELD_NUMBER = 11;
        private static final long serialVersionUID = 0;
        public int bitField0;
        public volatile Object build;
        public volatile Object deviceId;
        public long durationMillis;
        public byte memoizedIsInitialized;
        public List<PhoneEvent> phoneEvents;
        public int result;
        public List<SensorEvent> sensorEvents;
        public long startTimestampMillis;
        public int touchAreaHeight;
        public int touchAreaWidth;
        public List<TouchEvent> touchEvents;
        public int type;

        @Deprecated
        public static final Parser<Session> PARSER = new AbstractParser<Session>() { // from class: com.android.systemui.statusbar.phone.nano.TouchAnalyticsProto.Session.1
            @Override // com.google.protobuf.Parser
            public Session parsePartialFrom(CodedInputStream codedInputStream, ExtensionRegistryLite extensionRegistryLite) throws InvalidProtocolBufferException {
                return new Session(codedInputStream, extensionRegistryLite);
            }
        };
        private static final Session DEFAULT_INSTANCE = new Session();

        public interface PhoneEventOrBuilder extends MessageOrBuilder {
            long getTimeOffsetNanos();

            PhoneEvent.Type getType();

            boolean hasTimeOffsetNanos();

            boolean hasType();
        }

        public interface SensorEventOrBuilder extends MessageOrBuilder {
            long getTimeOffsetNanos();

            long getTimestamp();

            SensorEvent.Type getType();

            float getZvalues(int i);

            int getZvaluesCount();

            List<Float> getZvaluesList();

            boolean hasTimeOffsetNanos();

            boolean hasTimestamp();

            boolean hasType();
        }

        public interface TouchEventOrBuilder extends MessageOrBuilder {
            TouchEvent.Action getAction();

            int getActionIndex();

            TouchEvent.Pointer getPointers(int i);

            int getPointersCount();

            List<TouchEvent.Pointer> getPointersList();

            TouchEvent.PointerOrBuilder getPointersOrBuilder(int i);

            List<? extends TouchEvent.PointerOrBuilder> getPointersOrBuilderList();

            TouchEvent.BoundingBox getRemovedBoundingBox();

            TouchEvent.BoundingBoxOrBuilder getRemovedBoundingBoxOrBuilder();

            boolean getRemovedRedacted();

            long getTimeOffsetNanos();

            boolean hasAction();

            boolean hasActionIndex();

            boolean hasRemovedBoundingBox();

            boolean hasRemovedRedacted();

            boolean hasTimeOffsetNanos();
        }

        private Session(GeneratedMessageV3.Builder<?> builder) {
            super(builder);
            this.memoizedIsInitialized = (byte) -1;
        }

        public Session() {
            this.memoizedIsInitialized = (byte) -1;
            this.startTimestampMillis = 0L;
            this.durationMillis = 0L;
            this.build = "";
            this.result = 0;
            this.touchEvents = Collections.emptyList();
            this.sensorEvents = Collections.emptyList();
            this.touchAreaWidth = 0;
            this.touchAreaHeight = 0;
            this.type = 0;
            this.phoneEvents = Collections.emptyList();
            this.deviceId = "";
        }

        private Session(CodedInputStream codedInputStream, ExtensionRegistryLite extensionRegistryLite) throws InvalidProtocolBufferException {
            this();
            if (extensionRegistryLite == null) {
                throw new NullPointerException();
            }
            UnknownFieldSet.Builder builderNewBuilder = UnknownFieldSet.newBuilder();
            boolean z = false;
            int i = 0;
            while (!z) {
                try {
                    try {
                        try {
                            int tag = codedInputStream.readTag();
                            switch (tag) {
                                case 0:
                                    break;
                                case 8:
                                    this.bitField0 |= 1;
                                    this.startTimestampMillis = codedInputStream.readUInt64();
                                    continue;
                                case 16:
                                    this.bitField0 |= 2;
                                    this.durationMillis = codedInputStream.readUInt64();
                                    continue;
                                case 26:
                                    ByteString bytes = codedInputStream.readBytes();
                                    this.bitField0 = 4 | this.bitField0;
                                    this.build = bytes;
                                    continue;
                                case 32:
                                    int i2 = codedInputStream.readEnum();
                                    if (Result.valueOf(i2) == null) {
                                        builderNewBuilder.mergeVarintField(4, i2);
                                    } else {
                                        this.bitField0 |= 8;
                                        this.result = i2;
                                        continue;
                                    }
                                    break;
                                case 42:
                                    if ((i & 16) != 16) {
                                        this.touchEvents = new ArrayList();
                                        i |= 16;
                                    }
                                    this.touchEvents.add((TouchEvent) codedInputStream.readMessage(TouchEvent.PARSER, extensionRegistryLite));
                                    continue;
                                case 50:
                                    if ((i & 32) != 32) {
                                        this.sensorEvents = new ArrayList();
                                        i |= 32;
                                    }
                                    this.sensorEvents.add((SensorEvent) codedInputStream.readMessage(SensorEvent.PARSER, extensionRegistryLite));
                                    continue;
                                case 72:
                                    this.bitField0 |= 16;
                                    this.touchAreaWidth = codedInputStream.readInt32();
                                    continue;
                                case 80:
                                    this.bitField0 |= 32;
                                    this.touchAreaHeight = codedInputStream.readInt32();
                                    continue;
                                case 88:
                                    int i3 = codedInputStream.readEnum();
                                    if (Type.valueOf(i3) == null) {
                                        builderNewBuilder.mergeVarintField(11, i3);
                                    } else {
                                        this.bitField0 |= 64;
                                        this.type = i3;
                                        continue;
                                    }
                                    break;
                                case 98:
                                    if ((i & 512) != 512) {
                                        this.phoneEvents = new ArrayList();
                                        i |= 512;
                                    }
                                    this.phoneEvents.add((PhoneEvent) codedInputStream.readMessage(PhoneEvent.PARSER, extensionRegistryLite));
                                    continue;
                                case 106:
                                    ByteString bytes2 = codedInputStream.readBytes();
                                    this.bitField0 |= 128;
                                    this.deviceId = bytes2;
                                    continue;
                                default:
                                    if (!parseUnknownField(codedInputStream, builderNewBuilder, extensionRegistryLite, tag)) {
                                        break;
                                    }
                                    break;
                            }
                            z = true;
                        } catch (IOException e) {
                            throw new InvalidProtocolBufferException(e).setUnfinishedMessage(this);
                        }
                    } catch (InvalidProtocolBufferException e2) {
                        throw e2.setUnfinishedMessage(this);
                    }
                } catch (Throwable th) {
                    if ((i & 16) == 16) {
                        this.touchEvents = Collections.unmodifiableList(this.touchEvents);
                    }
                    if ((i & 32) == 32) {
                        this.sensorEvents = Collections.unmodifiableList(this.sensorEvents);
                    }
                    if ((i & 512) == 512) {
                        this.phoneEvents = Collections.unmodifiableList(this.phoneEvents);
                    }
                    this.unknownFields = builderNewBuilder.build();
                    makeExtensionsImmutable();
                    throw th;
                }
            }
            if ((i & 16) == 16) {
                this.touchEvents = Collections.unmodifiableList(this.touchEvents);
            }
            if ((i & 32) == 32) {
                this.sensorEvents = Collections.unmodifiableList(this.sensorEvents);
            }
            if ((i & 512) == 512) {
                this.phoneEvents = Collections.unmodifiableList(this.phoneEvents);
            }
            this.unknownFields = builderNewBuilder.build();
            makeExtensionsImmutable();
        }

        public static final Descriptors.Descriptor getDescriptor() {
            return TouchAnalyticsProto.internal_static_systemui_Session_descriptor;
        }

        public static Session parseFrom(ByteBuffer byteBuffer) throws InvalidProtocolBufferException {
            return PARSER.parseFrom(byteBuffer);
        }

        public static Session parseFrom(ByteBuffer byteBuffer, ExtensionRegistryLite extensionRegistryLite) throws InvalidProtocolBufferException {
            return PARSER.parseFrom(byteBuffer, extensionRegistryLite);
        }

        public static Session parseFrom(ByteString byteString) throws InvalidProtocolBufferException {
            return PARSER.parseFrom(byteString);
        }

        public static Session parseFrom(ByteString byteString, ExtensionRegistryLite extensionRegistryLite) throws InvalidProtocolBufferException {
            return PARSER.parseFrom(byteString, extensionRegistryLite);
        }

        public static Session parseFrom(byte[] bArr) throws InvalidProtocolBufferException {
            return PARSER.parseFrom(bArr);
        }

        public static Session parseFrom(byte[] bArr, ExtensionRegistryLite extensionRegistryLite) throws InvalidProtocolBufferException {
            return PARSER.parseFrom(bArr, extensionRegistryLite);
        }

        public static Session parseFrom(InputStream inputStream) throws IOException {
            return (Session) GeneratedMessageV3.parseWithIOException(PARSER, inputStream);
        }

        public static Session parseFrom(InputStream inputStream, ExtensionRegistryLite extensionRegistryLite) throws IOException {
            return (Session) GeneratedMessageV3.parseWithIOException(PARSER, inputStream, extensionRegistryLite);
        }

        public static Session parseDelimitedFrom(InputStream inputStream) throws IOException {
            return (Session) GeneratedMessageV3.parseDelimitedWithIOException(PARSER, inputStream);
        }

        public static Session parseDelimitedFrom(InputStream inputStream, ExtensionRegistryLite extensionRegistryLite) throws IOException {
            return (Session) GeneratedMessageV3.parseDelimitedWithIOException(PARSER, inputStream, extensionRegistryLite);
        }

        public static Session parseFrom(CodedInputStream codedInputStream) throws IOException {
            return (Session) GeneratedMessageV3.parseWithIOException(PARSER, codedInputStream);
        }

        public static Session parseFrom(CodedInputStream codedInputStream, ExtensionRegistryLite extensionRegistryLite) throws IOException {
            return (Session) GeneratedMessageV3.parseWithIOException(PARSER, codedInputStream, extensionRegistryLite);
        }

        public static Builder newBuilder() {
            return DEFAULT_INSTANCE.toBuilder();
        }

        public static Builder newBuilder(Session session) {
            return DEFAULT_INSTANCE.toBuilder().mergeFrom(session);
        }

        public static Session getDefaultInstance() {
            return DEFAULT_INSTANCE;
        }

        public static Parser<Session> parser() {
            return PARSER;
        }

        @Override // com.google.protobuf.GeneratedMessageV3, com.google.protobuf.MessageOrBuilder
        public final UnknownFieldSet getUnknownFields() {
            return this.unknownFields;
        }

        @Override // com.google.protobuf.GeneratedMessageV3
        protected GeneratedMessageV3.FieldAccessorTable internalGetFieldAccessorTable() {
            return TouchAnalyticsProto.internal_static_systemui_Session_fieldAccessorTable.ensureFieldAccessorsInitialized(Session.class, Builder.class);
        }

        @Override // com.android.systemui.statusbar.phone.nano.TouchAnalyticsProto.SessionOrBuilder
        public boolean hasStartTimestampMillis() {
            return (this.bitField0 & 1) == 1;
        }

        @Override // com.android.systemui.statusbar.phone.nano.TouchAnalyticsProto.SessionOrBuilder
        public long getStartTimestampMillis() {
            return this.startTimestampMillis;
        }

        @Override // com.android.systemui.statusbar.phone.nano.TouchAnalyticsProto.SessionOrBuilder
        public boolean hasDurationMillis() {
            return (this.bitField0 & 2) == 2;
        }

        @Override // com.android.systemui.statusbar.phone.nano.TouchAnalyticsProto.SessionOrBuilder
        public long getDurationMillis() {
            return this.durationMillis;
        }

        @Override // com.android.systemui.statusbar.phone.nano.TouchAnalyticsProto.SessionOrBuilder
        public boolean hasBuild() {
            return (this.bitField0 & 4) == 4;
        }

        @Override // com.android.systemui.statusbar.phone.nano.TouchAnalyticsProto.SessionOrBuilder
        public String getBuild() {
            Object obj = this.build;
            if (obj instanceof String) {
                return (String) obj;
            }
            ByteString byteString = (ByteString) obj;
            String stringUtf8 = byteString.toStringUtf8();
            if (byteString.isValidUtf8()) {
                this.build = stringUtf8;
            }
            return stringUtf8;
        }

        @Override // com.android.systemui.statusbar.phone.nano.TouchAnalyticsProto.SessionOrBuilder
        public ByteString getBuildBytes() {
            Object obj = this.build;
            if (obj instanceof String) {
                ByteString byteStringCopyFromUtf8 = ByteString.copyFromUtf8((String) obj);
                this.build = byteStringCopyFromUtf8;
                return byteStringCopyFromUtf8;
            }
            return (ByteString) obj;
        }

        @Override // com.android.systemui.statusbar.phone.nano.TouchAnalyticsProto.SessionOrBuilder
        public boolean hasResult() {
            return (this.bitField0 & 8) == 8;
        }

        @Override // com.android.systemui.statusbar.phone.nano.TouchAnalyticsProto.SessionOrBuilder
        public Result getResult() {
            Result resultValueOf = Result.valueOf(this.result);
            return resultValueOf == null ? Result.FAILURE : resultValueOf;
        }

        @Override // com.android.systemui.statusbar.phone.nano.TouchAnalyticsProto.SessionOrBuilder
        public List<TouchEvent> getTouchEventsList() {
            return this.touchEvents;
        }

        @Override // com.android.systemui.statusbar.phone.nano.TouchAnalyticsProto.SessionOrBuilder
        public List<? extends TouchEventOrBuilder> getTouchEventsOrBuilderList() {
            return this.touchEvents;
        }

        @Override // com.android.systemui.statusbar.phone.nano.TouchAnalyticsProto.SessionOrBuilder
        public int getTouchEventsCount() {
            return this.touchEvents.size();
        }

        @Override // com.android.systemui.statusbar.phone.nano.TouchAnalyticsProto.SessionOrBuilder
        public TouchEvent getTouchEvents(int i) {
            return this.touchEvents.get(i);
        }

        @Override // com.android.systemui.statusbar.phone.nano.TouchAnalyticsProto.SessionOrBuilder
        public TouchEventOrBuilder getTouchEventsOrBuilder(int i) {
            return this.touchEvents.get(i);
        }

        @Override // com.android.systemui.statusbar.phone.nano.TouchAnalyticsProto.SessionOrBuilder
        public List<SensorEvent> getSensorEventsList() {
            return this.sensorEvents;
        }

        @Override // com.android.systemui.statusbar.phone.nano.TouchAnalyticsProto.SessionOrBuilder
        public List<? extends SensorEventOrBuilder> getSensorEventsOrBuilderList() {
            return this.sensorEvents;
        }

        @Override // com.android.systemui.statusbar.phone.nano.TouchAnalyticsProto.SessionOrBuilder
        public int getSensorEventsCount() {
            return this.sensorEvents.size();
        }

        @Override // com.android.systemui.statusbar.phone.nano.TouchAnalyticsProto.SessionOrBuilder
        public SensorEvent getSensorEvents(int i) {
            return this.sensorEvents.get(i);
        }

        @Override // com.android.systemui.statusbar.phone.nano.TouchAnalyticsProto.SessionOrBuilder
        public SensorEventOrBuilder getSensorEventsOrBuilder(int i) {
            return this.sensorEvents.get(i);
        }

        @Override // com.android.systemui.statusbar.phone.nano.TouchAnalyticsProto.SessionOrBuilder
        public boolean hasTouchAreaWidth() {
            return (this.bitField0 & 16) == 16;
        }

        @Override // com.android.systemui.statusbar.phone.nano.TouchAnalyticsProto.SessionOrBuilder
        public int getTouchAreaWidth() {
            return this.touchAreaWidth;
        }

        @Override // com.android.systemui.statusbar.phone.nano.TouchAnalyticsProto.SessionOrBuilder
        public boolean hasTouchAreaHeight() {
            return (this.bitField0 & 32) == 32;
        }

        @Override // com.android.systemui.statusbar.phone.nano.TouchAnalyticsProto.SessionOrBuilder
        public int getTouchAreaHeight() {
            return this.touchAreaHeight;
        }

        @Override // com.android.systemui.statusbar.phone.nano.TouchAnalyticsProto.SessionOrBuilder
        public boolean hasType() {
            return (this.bitField0 & 64) == 64;
        }

        @Override // com.android.systemui.statusbar.phone.nano.TouchAnalyticsProto.SessionOrBuilder
        public Type getType() {
            Type typeValueOf = Type.valueOf(this.type);
            return typeValueOf == null ? Type.RESERVED_1 : typeValueOf;
        }

        @Override // com.android.systemui.statusbar.phone.nano.TouchAnalyticsProto.SessionOrBuilder
        public List<PhoneEvent> getPhoneEventsList() {
            return this.phoneEvents;
        }

        @Override // com.android.systemui.statusbar.phone.nano.TouchAnalyticsProto.SessionOrBuilder
        public List<? extends PhoneEventOrBuilder> getPhoneEventsOrBuilderList() {
            return this.phoneEvents;
        }

        @Override // com.android.systemui.statusbar.phone.nano.TouchAnalyticsProto.SessionOrBuilder
        public int getPhoneEventsCount() {
            return this.phoneEvents.size();
        }

        @Override // com.android.systemui.statusbar.phone.nano.TouchAnalyticsProto.SessionOrBuilder
        public PhoneEvent getPhoneEvents(int i) {
            return this.phoneEvents.get(i);
        }

        @Override // com.android.systemui.statusbar.phone.nano.TouchAnalyticsProto.SessionOrBuilder
        public PhoneEventOrBuilder getPhoneEventsOrBuilder(int i) {
            return this.phoneEvents.get(i);
        }

        @Override // com.android.systemui.statusbar.phone.nano.TouchAnalyticsProto.SessionOrBuilder
        public boolean hasDeviceId() {
            return (this.bitField0 & 128) == 128;
        }

        @Override // com.android.systemui.statusbar.phone.nano.TouchAnalyticsProto.SessionOrBuilder
        public String getDeviceId() {
            Object obj = this.deviceId;
            if (obj instanceof String) {
                return (String) obj;
            }
            ByteString byteString = (ByteString) obj;
            String stringUtf8 = byteString.toStringUtf8();
            if (byteString.isValidUtf8()) {
                this.deviceId = stringUtf8;
            }
            return stringUtf8;
        }

        @Override // com.android.systemui.statusbar.phone.nano.TouchAnalyticsProto.SessionOrBuilder
        public ByteString getDeviceIdBytes() {
            Object obj = this.deviceId;
            if (obj instanceof String) {
                ByteString byteStringCopyFromUtf8 = ByteString.copyFromUtf8((String) obj);
                this.deviceId = byteStringCopyFromUtf8;
                return byteStringCopyFromUtf8;
            }
            return (ByteString) obj;
        }

        @Override // com.google.protobuf.GeneratedMessageV3, com.google.protobuf.AbstractMessage, com.google.protobuf.MessageLiteOrBuilder
        public final boolean isInitialized() {
            byte b = this.memoizedIsInitialized;
            if (b == 1) {
                return true;
            }
            if (b == 0) {
                return false;
            }
            this.memoizedIsInitialized = (byte) 1;
            return true;
        }

        @Override // com.google.protobuf.GeneratedMessageV3, com.google.protobuf.AbstractMessage, com.google.protobuf.MessageLite
        public void writeTo(CodedOutputStream codedOutputStream) throws IOException {
            if ((this.bitField0 & 1) == 1) {
                codedOutputStream.writeUInt64(1, this.startTimestampMillis);
            }
            if ((this.bitField0 & 2) == 2) {
                codedOutputStream.writeUInt64(2, this.durationMillis);
            }
            if ((this.bitField0 & 4) == 4) {
                GeneratedMessageV3.writeString(codedOutputStream, 3, this.build);
            }
            if ((this.bitField0 & 8) == 8) {
                codedOutputStream.writeEnum(4, this.result);
            }
            for (int i = 0; i < this.touchEvents.size(); i++) {
                codedOutputStream.writeMessage(5, this.touchEvents.get(i));
            }
            for (int i2 = 0; i2 < this.sensorEvents.size(); i2++) {
                codedOutputStream.writeMessage(6, this.sensorEvents.get(i2));
            }
            if ((this.bitField0 & 16) == 16) {
                codedOutputStream.writeInt32(9, this.touchAreaWidth);
            }
            if ((this.bitField0 & 32) == 32) {
                codedOutputStream.writeInt32(10, this.touchAreaHeight);
            }
            if ((this.bitField0 & 64) == 64) {
                codedOutputStream.writeEnum(11, this.type);
            }
            for (int i3 = 0; i3 < this.phoneEvents.size(); i3++) {
                codedOutputStream.writeMessage(12, this.phoneEvents.get(i3));
            }
            if ((this.bitField0 & 128) == 128) {
                GeneratedMessageV3.writeString(codedOutputStream, 13, this.deviceId);
            }
            this.unknownFields.writeTo(codedOutputStream);
        }

        @Override // com.google.protobuf.GeneratedMessageV3, com.google.protobuf.AbstractMessage, com.google.protobuf.MessageLite
        public int getSerializedSize() {
            int i = this.memoizedSize;
            if (i != -1) {
                return i;
            }
            int iComputeUInt64Size = (this.bitField0 & 1) == 1 ? CodedOutputStream.computeUInt64Size(1, this.startTimestampMillis) + 0 : 0;
            if ((this.bitField0 & 2) == 2) {
                iComputeUInt64Size += CodedOutputStream.computeUInt64Size(2, this.durationMillis);
            }
            if ((this.bitField0 & 4) == 4) {
                iComputeUInt64Size += GeneratedMessageV3.computeStringSize(3, this.build);
            }
            if ((this.bitField0 & 8) == 8) {
                iComputeUInt64Size += CodedOutputStream.computeEnumSize(4, this.result);
            }
            int iComputeStringSize = iComputeUInt64Size;
            for (int i2 = 0; i2 < this.touchEvents.size(); i2++) {
                iComputeStringSize += CodedOutputStream.computeMessageSize(5, this.touchEvents.get(i2));
            }
            for (int i3 = 0; i3 < this.sensorEvents.size(); i3++) {
                iComputeStringSize += CodedOutputStream.computeMessageSize(6, this.sensorEvents.get(i3));
            }
            if ((this.bitField0 & 16) == 16) {
                iComputeStringSize += CodedOutputStream.computeInt32Size(9, this.touchAreaWidth);
            }
            if ((this.bitField0 & 32) == 32) {
                iComputeStringSize += CodedOutputStream.computeInt32Size(10, this.touchAreaHeight);
            }
            if ((this.bitField0 & 64) == 64) {
                iComputeStringSize += CodedOutputStream.computeEnumSize(11, this.type);
            }
            for (int i4 = 0; i4 < this.phoneEvents.size(); i4++) {
                iComputeStringSize += CodedOutputStream.computeMessageSize(12, this.phoneEvents.get(i4));
            }
            if ((this.bitField0 & 128) == 128) {
                iComputeStringSize += GeneratedMessageV3.computeStringSize(13, this.deviceId);
            }
            int serializedSize = iComputeStringSize + this.unknownFields.getSerializedSize();
            this.memoizedSize = serializedSize;
            return serializedSize;
        }

        @Override // com.google.protobuf.AbstractMessage, com.google.protobuf.Message
        public boolean equals(Object obj) {
            if (obj == this) {
                return true;
            }
            if (!(obj instanceof Session)) {
                return super.equals(obj);
            }
            Session session = (Session) obj;
            boolean z = hasStartTimestampMillis() == session.hasStartTimestampMillis();
            if (hasStartTimestampMillis()) {
                z = z && getStartTimestampMillis() == session.getStartTimestampMillis();
            }
            boolean z2 = z && hasDurationMillis() == session.hasDurationMillis();
            if (hasDurationMillis()) {
                z2 = z2 && getDurationMillis() == session.getDurationMillis();
            }
            boolean z3 = z2 && hasBuild() == session.hasBuild();
            if (hasBuild()) {
                z3 = z3 && getBuild().equals(session.getBuild());
            }
            boolean z4 = z3 && hasResult() == session.hasResult();
            if (hasResult()) {
                z4 = z4 && this.result == session.result;
            }
            boolean z5 = ((z4 && getTouchEventsList().equals(session.getTouchEventsList())) && getSensorEventsList().equals(session.getSensorEventsList())) && hasTouchAreaWidth() == session.hasTouchAreaWidth();
            if (hasTouchAreaWidth()) {
                z5 = z5 && getTouchAreaWidth() == session.getTouchAreaWidth();
            }
            boolean z6 = z5 && hasTouchAreaHeight() == session.hasTouchAreaHeight();
            if (hasTouchAreaHeight()) {
                z6 = z6 && getTouchAreaHeight() == session.getTouchAreaHeight();
            }
            boolean z7 = z6 && hasType() == session.hasType();
            if (hasType()) {
                z7 = z7 && this.type == session.type;
            }
            boolean z8 = (z7 && getPhoneEventsList().equals(session.getPhoneEventsList())) && hasDeviceId() == session.hasDeviceId();
            if (hasDeviceId()) {
                z8 = z8 && getDeviceId().equals(session.getDeviceId());
            }
            return z8 && this.unknownFields.equals(session.unknownFields);
        }

        @Override // com.google.protobuf.AbstractMessage, com.google.protobuf.Message
        public int hashCode() {
            if (this.memoizedHashCode != 0) {
                return this.memoizedHashCode;
            }
            int iHashCode = 779 + getDescriptor().hashCode();
            if (hasStartTimestampMillis()) {
                iHashCode = (((iHashCode * 37) + 1) * 53) + Internal.hashLong(getStartTimestampMillis());
            }
            if (hasDurationMillis()) {
                iHashCode = (((iHashCode * 37) + 2) * 53) + Internal.hashLong(getDurationMillis());
            }
            if (hasBuild()) {
                iHashCode = (((iHashCode * 37) + 3) * 53) + getBuild().hashCode();
            }
            if (hasResult()) {
                iHashCode = (((iHashCode * 37) + 4) * 53) + this.result;
            }
            if (getTouchEventsCount() > 0) {
                iHashCode = (((iHashCode * 37) + 5) * 53) + getTouchEventsList().hashCode();
            }
            if (getSensorEventsCount() > 0) {
                iHashCode = (((iHashCode * 37) + 6) * 53) + getSensorEventsList().hashCode();
            }
            if (hasTouchAreaWidth()) {
                iHashCode = (((iHashCode * 37) + 9) * 53) + getTouchAreaWidth();
            }
            if (hasTouchAreaHeight()) {
                iHashCode = (((iHashCode * 37) + 10) * 53) + getTouchAreaHeight();
            }
            if (hasType()) {
                iHashCode = (((iHashCode * 37) + 11) * 53) + this.type;
            }
            if (getPhoneEventsCount() > 0) {
                iHashCode = (((iHashCode * 37) + 12) * 53) + getPhoneEventsList().hashCode();
            }
            if (hasDeviceId()) {
                iHashCode = (((iHashCode * 37) + 13) * 53) + getDeviceId().hashCode();
            }
            int iHashCode2 = (iHashCode * 29) + this.unknownFields.hashCode();
            this.memoizedHashCode = iHashCode2;
            return iHashCode2;
        }

        @Override // com.google.protobuf.MessageLite, com.google.protobuf.Message
        public Builder newBuilderForType() {
            return newBuilder();
        }

        @Override // com.google.protobuf.MessageLite, com.google.protobuf.Message
        public Builder toBuilder() {
            return this == DEFAULT_INSTANCE ? new Builder() : new Builder().mergeFrom(this);
        }

        /* JADX INFO: Access modifiers changed from: protected */
        @Override // com.google.protobuf.GeneratedMessageV3
        public Builder newBuilderForType(GeneratedMessageV3.BuilderParent builderParent) {
            return new Builder(builderParent);
        }

        @Override // com.google.protobuf.GeneratedMessageV3, com.google.protobuf.MessageLite, com.google.protobuf.Message
        public Parser<Session> getParserForType() {
            return PARSER;
        }

        @Override // com.google.protobuf.MessageLiteOrBuilder, com.google.protobuf.MessageOrBuilder
        public Session getDefaultInstanceForType() {
            return DEFAULT_INSTANCE;
        }

        public enum Result implements ProtocolMessageEnum {
            FAILURE(0),
            SUCCESS(1),
            UNKNOWN(2);

            public static final int FAILURE_VALUE = 0;
            public static final int SUCCESS_VALUE = 1;
            public static final int UNKNOWN_VALUE = 2;
            private final int value;
            private static final Internal.EnumLiteMap<Result> internalValueMap = new Internal.EnumLiteMap<Result>() { // from class: com.android.systemui.statusbar.phone.nano.TouchAnalyticsProto.Session.Result.1
                @Override // com.google.protobuf.Internal.EnumLiteMap
                public Result findValueByNumber(int i) {
                    return Result.forNumber(i);
                }
            };
            private static final Result[] VALUES = values();

            Result(int i) {
                this.value = i;
            }

            @Deprecated
            public static Result valueOf(int i) {
                return forNumber(i);
            }

            public static Result forNumber(int i) {
                if (i == 0) {
                    return FAILURE;
                }
                if (i == 1) {
                    return SUCCESS;
                }
                if (i != 2) {
                    return null;
                }
                return UNKNOWN;
            }

            public static Internal.EnumLiteMap<Result> internalGetValueMap() {
                return internalValueMap;
            }

            public static final Descriptors.EnumDescriptor getDescriptor() {
                return Session.getDescriptor().getEnumTypes().get(0);
            }

            public static Result valueOf(Descriptors.EnumValueDescriptor enumValueDescriptor) {
                if (enumValueDescriptor.getType() != getDescriptor()) {
                    throw new IllegalArgumentException("EnumValueDescriptor is not for this type.");
                }
                return VALUES[enumValueDescriptor.getIndex()];
            }

            @Override // com.google.protobuf.ProtocolMessageEnum, com.google.protobuf.Internal.EnumLite
            public final int getNumber() {
                return this.value;
            }

            @Override // com.google.protobuf.ProtocolMessageEnum
            public final Descriptors.EnumValueDescriptor getValueDescriptor() {
                return getDescriptor().getValues().get(ordinal());
            }

            @Override // com.google.protobuf.ProtocolMessageEnum
            public final Descriptors.EnumDescriptor getDescriptorForType() {
                return getDescriptor();
            }
        }

        public enum Type implements ProtocolMessageEnum {
            RESERVED_1(0),
            RESERVED_2(1),
            RANDOM_WAKEUP(2),
            REAL(3),
            REJECTED_TOUCH_REPORT(4);

            public static final int RANDOM_WAKEUP_VALUE = 2;
            public static final int REAL_VALUE = 3;
            public static final int REJECTED_TOUCH_REPORT_VALUE = 4;
            public static final int RESERVED_1_VALUE = 0;
            public static final int RESERVED_2_VALUE = 1;
            private final int value;
            private static final Internal.EnumLiteMap<Type> internalValueMap = new Internal.EnumLiteMap<Type>() { // from class: com.android.systemui.statusbar.phone.nano.TouchAnalyticsProto.Session.Type.1
                @Override // com.google.protobuf.Internal.EnumLiteMap
                public Type findValueByNumber(int i) {
                    return Type.forNumber(i);
                }
            };
            private static final Type[] VALUES = values();

            Type(int i) {
                this.value = i;
            }

            @Deprecated
            public static Type valueOf(int i) {
                return forNumber(i);
            }

            public static Type forNumber(int i) {
                if (i == 0) {
                    return RESERVED_1;
                }
                if (i == 1) {
                    return RESERVED_2;
                }
                if (i == 2) {
                    return RANDOM_WAKEUP;
                }
                if (i == 3) {
                    return REAL;
                }
                if (i != 4) {
                    return null;
                }
                return REJECTED_TOUCH_REPORT;
            }

            public static Internal.EnumLiteMap<Type> internalGetValueMap() {
                return internalValueMap;
            }

            public static final Descriptors.EnumDescriptor getDescriptor() {
                return Session.getDescriptor().getEnumTypes().get(1);
            }

            public static Type valueOf(Descriptors.EnumValueDescriptor enumValueDescriptor) {
                if (enumValueDescriptor.getType() != getDescriptor()) {
                    throw new IllegalArgumentException("EnumValueDescriptor is not for this type.");
                }
                return VALUES[enumValueDescriptor.getIndex()];
            }

            @Override // com.google.protobuf.ProtocolMessageEnum, com.google.protobuf.Internal.EnumLite
            public final int getNumber() {
                return this.value;
            }

            @Override // com.google.protobuf.ProtocolMessageEnum
            public final Descriptors.EnumValueDescriptor getValueDescriptor() {
                return getDescriptor().getValues().get(ordinal());
            }

            @Override // com.google.protobuf.ProtocolMessageEnum
            public final Descriptors.EnumDescriptor getDescriptorForType() {
                return getDescriptor();
            }
        }

        public static final class TouchEvent extends GeneratedMessageV3 implements TouchEventOrBuilder {
            public static final int ACTIONINDEX_FIELD_NUMBER = 3;
            public static final int ACTION_FIELD_NUMBER = 2;
            public static final int POINTERS_FIELD_NUMBER = 4;
            public static final int REMOVED_BOUNDINGBOX_FIELD_NUMBER = 6;
            public static final int REMOVED_REDACTED_FIELD_NUMBER = 5;
            public static final int TIMEOFFSETNANOS_FIELD_NUMBER = 1;
            private static final long serialVersionUID = 0;
            public int action;
            public int actionIndex;
            public int bitField0;
            public byte memoizedIsInitialized;
            public List<Pointer> pointers;
            public BoundingBox removedBoundingBox;
            public boolean removedRedacted;
            public long timeOffsetNanos;

            @Deprecated
            public static final Parser<TouchEvent> PARSER = new AbstractParser<TouchEvent>() { // from class: com.android.systemui.statusbar.phone.nano.TouchAnalyticsProto.Session.TouchEvent.1
                @Override // com.google.protobuf.Parser
                public TouchEvent parsePartialFrom(CodedInputStream codedInputStream, ExtensionRegistryLite extensionRegistryLite) throws InvalidProtocolBufferException {
                    return new TouchEvent(codedInputStream, extensionRegistryLite);
                }
            };
            private static final TouchEvent DEFAULT_INSTANCE = new TouchEvent();

            public interface BoundingBoxOrBuilder extends MessageOrBuilder {
                float getHeight();

                float getWidth();

                boolean hasHeight();

                boolean hasWidth();
            }

            public interface PointerOrBuilder extends MessageOrBuilder {
                int getId();

                float getPressure();

                BoundingBox getRemovedBoundingBox();

                BoundingBoxOrBuilder getRemovedBoundingBoxOrBuilder();

                float getRemovedLength();

                float getSize();

                float getX();

                float getY();

                boolean hasId();

                boolean hasPressure();

                boolean hasRemovedBoundingBox();

                boolean hasRemovedLength();

                boolean hasSize();

                boolean hasX();

                boolean hasY();
            }

            private TouchEvent(GeneratedMessageV3.Builder<?> builder) {
                super(builder);
                this.memoizedIsInitialized = (byte) -1;
            }

            public TouchEvent() {
                this.memoizedIsInitialized = (byte) -1;
                this.timeOffsetNanos = 0L;
                this.action = 0;
                this.actionIndex = 0;
                this.pointers = Collections.emptyList();
                this.removedRedacted = false;
            }

            private TouchEvent(CodedInputStream codedInputStream, ExtensionRegistryLite extensionRegistryLite) throws InvalidProtocolBufferException {
                this();
                if (extensionRegistryLite == null) {
                    throw new NullPointerException();
                }
                UnknownFieldSet.Builder builderNewBuilder = UnknownFieldSet.newBuilder();
                boolean z = false;
                int i = 0;
                while (!z) {
                    try {
                        try {
                            int tag = codedInputStream.readTag();
                            if (tag != 0) {
                                if (tag == 8) {
                                    this.bitField0 |= 1;
                                    this.timeOffsetNanos = codedInputStream.readUInt64();
                                } else if (tag == 16) {
                                    int i2 = codedInputStream.readEnum();
                                    if (Action.valueOf(i2) == null) {
                                        builderNewBuilder.mergeVarintField(2, i2);
                                    } else {
                                        this.bitField0 |= 2;
                                        this.action = i2;
                                    }
                                } else if (tag == 24) {
                                    this.bitField0 |= 4;
                                    this.actionIndex = codedInputStream.readInt32();
                                } else if (tag == 34) {
                                    if ((i & 8) != 8) {
                                        this.pointers = new ArrayList();
                                        i |= 8;
                                    }
                                    this.pointers.add((Pointer) codedInputStream.readMessage(Pointer.PARSER, extensionRegistryLite));
                                } else if (tag == 40) {
                                    this.bitField0 |= 8;
                                    this.removedRedacted = codedInputStream.readBool();
                                } else if (tag == 50) {
                                    BoundingBox.Builder builder = (this.bitField0 & 16) == 16 ? this.removedBoundingBox.toBuilder() : null;
                                    this.removedBoundingBox = (BoundingBox) codedInputStream.readMessage(BoundingBox.PARSER, extensionRegistryLite);
                                    if (builder != null) {
                                        builder.mergeFrom(this.removedBoundingBox);
                                        this.removedBoundingBox = builder.buildPartial();
                                    }
                                    this.bitField0 |= 16;
                                } else if (!parseUnknownField(codedInputStream, builderNewBuilder, extensionRegistryLite, tag)) {
                                }
                            }
                            z = true;
                        } catch (InvalidProtocolBufferException e) {
                            throw e.setUnfinishedMessage(this);
                        } catch (IOException e2) {
                            throw new InvalidProtocolBufferException(e2).setUnfinishedMessage(this);
                        }
                    } catch (Throwable th) {
                        if ((i & 8) == 8) {
                            this.pointers = Collections.unmodifiableList(this.pointers);
                        }
                        this.unknownFields = builderNewBuilder.build();
                        makeExtensionsImmutable();
                        throw th;
                    }
                }
                if ((i & 8) == 8) {
                    this.pointers = Collections.unmodifiableList(this.pointers);
                }
                this.unknownFields = builderNewBuilder.build();
                makeExtensionsImmutable();
            }

            public static final Descriptors.Descriptor getDescriptor() {
                return TouchAnalyticsProto.internal_static_systemui_Session_TouchEvent_descriptor;
            }

            public static TouchEvent parseFrom(ByteBuffer byteBuffer) throws InvalidProtocolBufferException {
                return PARSER.parseFrom(byteBuffer);
            }

            public static TouchEvent parseFrom(ByteBuffer byteBuffer, ExtensionRegistryLite extensionRegistryLite) throws InvalidProtocolBufferException {
                return PARSER.parseFrom(byteBuffer, extensionRegistryLite);
            }

            public static TouchEvent parseFrom(ByteString byteString) throws InvalidProtocolBufferException {
                return PARSER.parseFrom(byteString);
            }

            public static TouchEvent parseFrom(ByteString byteString, ExtensionRegistryLite extensionRegistryLite) throws InvalidProtocolBufferException {
                return PARSER.parseFrom(byteString, extensionRegistryLite);
            }

            public static TouchEvent parseFrom(byte[] bArr) throws InvalidProtocolBufferException {
                return PARSER.parseFrom(bArr);
            }

            public static TouchEvent parseFrom(byte[] bArr, ExtensionRegistryLite extensionRegistryLite) throws InvalidProtocolBufferException {
                return PARSER.parseFrom(bArr, extensionRegistryLite);
            }

            public static TouchEvent parseFrom(InputStream inputStream) throws IOException {
                return (TouchEvent) GeneratedMessageV3.parseWithIOException(PARSER, inputStream);
            }

            public static TouchEvent parseFrom(InputStream inputStream, ExtensionRegistryLite extensionRegistryLite) throws IOException {
                return (TouchEvent) GeneratedMessageV3.parseWithIOException(PARSER, inputStream, extensionRegistryLite);
            }

            public static TouchEvent parseDelimitedFrom(InputStream inputStream) throws IOException {
                return (TouchEvent) GeneratedMessageV3.parseDelimitedWithIOException(PARSER, inputStream);
            }

            public static TouchEvent parseDelimitedFrom(InputStream inputStream, ExtensionRegistryLite extensionRegistryLite) throws IOException {
                return (TouchEvent) GeneratedMessageV3.parseDelimitedWithIOException(PARSER, inputStream, extensionRegistryLite);
            }

            public static TouchEvent parseFrom(CodedInputStream codedInputStream) throws IOException {
                return (TouchEvent) GeneratedMessageV3.parseWithIOException(PARSER, codedInputStream);
            }

            public static TouchEvent parseFrom(CodedInputStream codedInputStream, ExtensionRegistryLite extensionRegistryLite) throws IOException {
                return (TouchEvent) GeneratedMessageV3.parseWithIOException(PARSER, codedInputStream, extensionRegistryLite);
            }

            public static Builder newBuilder() {
                return DEFAULT_INSTANCE.toBuilder();
            }

            public static Builder newBuilder(TouchEvent touchEvent) {
                return DEFAULT_INSTANCE.toBuilder().mergeFrom(touchEvent);
            }

            public static TouchEvent getDefaultInstance() {
                return DEFAULT_INSTANCE;
            }

            public static Parser<TouchEvent> parser() {
                return PARSER;
            }

            @Override // com.google.protobuf.GeneratedMessageV3, com.google.protobuf.MessageOrBuilder
            public final UnknownFieldSet getUnknownFields() {
                return this.unknownFields;
            }

            @Override // com.google.protobuf.GeneratedMessageV3
            protected GeneratedMessageV3.FieldAccessorTable internalGetFieldAccessorTable() {
                return TouchAnalyticsProto.internal_static_systemui_Session_TouchEvent_fieldAccessorTable.ensureFieldAccessorsInitialized(TouchEvent.class, Builder.class);
            }

            @Override // com.android.systemui.statusbar.phone.nano.TouchAnalyticsProto.Session.TouchEventOrBuilder
            public boolean hasTimeOffsetNanos() {
                return (this.bitField0 & 1) == 1;
            }

            @Override // com.android.systemui.statusbar.phone.nano.TouchAnalyticsProto.Session.TouchEventOrBuilder
            public long getTimeOffsetNanos() {
                return this.timeOffsetNanos;
            }

            @Override // com.android.systemui.statusbar.phone.nano.TouchAnalyticsProto.Session.TouchEventOrBuilder
            public boolean hasAction() {
                return (this.bitField0 & 2) == 2;
            }

            @Override // com.android.systemui.statusbar.phone.nano.TouchAnalyticsProto.Session.TouchEventOrBuilder
            public Action getAction() {
                Action actionValueOf = Action.valueOf(this.action);
                return actionValueOf == null ? Action.DOWN : actionValueOf;
            }

            @Override // com.android.systemui.statusbar.phone.nano.TouchAnalyticsProto.Session.TouchEventOrBuilder
            public boolean hasActionIndex() {
                return (this.bitField0 & 4) == 4;
            }

            @Override // com.android.systemui.statusbar.phone.nano.TouchAnalyticsProto.Session.TouchEventOrBuilder
            public int getActionIndex() {
                return this.actionIndex;
            }

            @Override // com.android.systemui.statusbar.phone.nano.TouchAnalyticsProto.Session.TouchEventOrBuilder
            public List<Pointer> getPointersList() {
                return this.pointers;
            }

            @Override // com.android.systemui.statusbar.phone.nano.TouchAnalyticsProto.Session.TouchEventOrBuilder
            public List<? extends PointerOrBuilder> getPointersOrBuilderList() {
                return this.pointers;
            }

            @Override // com.android.systemui.statusbar.phone.nano.TouchAnalyticsProto.Session.TouchEventOrBuilder
            public int getPointersCount() {
                return this.pointers.size();
            }

            @Override // com.android.systemui.statusbar.phone.nano.TouchAnalyticsProto.Session.TouchEventOrBuilder
            public Pointer getPointers(int i) {
                return this.pointers.get(i);
            }

            @Override // com.android.systemui.statusbar.phone.nano.TouchAnalyticsProto.Session.TouchEventOrBuilder
            public PointerOrBuilder getPointersOrBuilder(int i) {
                return this.pointers.get(i);
            }

            @Override // com.android.systemui.statusbar.phone.nano.TouchAnalyticsProto.Session.TouchEventOrBuilder
            public boolean hasRemovedRedacted() {
                return (this.bitField0 & 8) == 8;
            }

            @Override // com.android.systemui.statusbar.phone.nano.TouchAnalyticsProto.Session.TouchEventOrBuilder
            public boolean getRemovedRedacted() {
                return this.removedRedacted;
            }

            @Override // com.android.systemui.statusbar.phone.nano.TouchAnalyticsProto.Session.TouchEventOrBuilder
            public boolean hasRemovedBoundingBox() {
                return (this.bitField0 & 16) == 16;
            }

            @Override // com.android.systemui.statusbar.phone.nano.TouchAnalyticsProto.Session.TouchEventOrBuilder
            public BoundingBox getRemovedBoundingBox() {
                BoundingBox boundingBox = this.removedBoundingBox;
                return boundingBox == null ? BoundingBox.getDefaultInstance() : boundingBox;
            }

            @Override // com.android.systemui.statusbar.phone.nano.TouchAnalyticsProto.Session.TouchEventOrBuilder
            public BoundingBoxOrBuilder getRemovedBoundingBoxOrBuilder() {
                BoundingBox boundingBox = this.removedBoundingBox;
                return boundingBox == null ? BoundingBox.getDefaultInstance() : boundingBox;
            }

            @Override // com.google.protobuf.GeneratedMessageV3, com.google.protobuf.AbstractMessage, com.google.protobuf.MessageLiteOrBuilder
            public final boolean isInitialized() {
                byte b = this.memoizedIsInitialized;
                if (b == 1) {
                    return true;
                }
                if (b == 0) {
                    return false;
                }
                this.memoizedIsInitialized = (byte) 1;
                return true;
            }

            @Override // com.google.protobuf.GeneratedMessageV3, com.google.protobuf.AbstractMessage, com.google.protobuf.MessageLite
            public void writeTo(CodedOutputStream codedOutputStream) throws IOException {
                if ((this.bitField0 & 1) == 1) {
                    codedOutputStream.writeUInt64(1, this.timeOffsetNanos);
                }
                if ((this.bitField0 & 2) == 2) {
                    codedOutputStream.writeEnum(2, this.action);
                }
                if ((this.bitField0 & 4) == 4) {
                    codedOutputStream.writeInt32(3, this.actionIndex);
                }
                for (int i = 0; i < this.pointers.size(); i++) {
                    codedOutputStream.writeMessage(4, this.pointers.get(i));
                }
                if ((this.bitField0 & 8) == 8) {
                    codedOutputStream.writeBool(5, this.removedRedacted);
                }
                if ((this.bitField0 & 16) == 16) {
                    codedOutputStream.writeMessage(6, getRemovedBoundingBox());
                }
                this.unknownFields.writeTo(codedOutputStream);
            }

            @Override // com.google.protobuf.GeneratedMessageV3, com.google.protobuf.AbstractMessage, com.google.protobuf.MessageLite
            public int getSerializedSize() {
                int i = this.memoizedSize;
                if (i != -1) {
                    return i;
                }
                int iComputeUInt64Size = (this.bitField0 & 1) == 1 ? CodedOutputStream.computeUInt64Size(1, this.timeOffsetNanos) + 0 : 0;
                if ((this.bitField0 & 2) == 2) {
                    iComputeUInt64Size += CodedOutputStream.computeEnumSize(2, this.action);
                }
                if ((this.bitField0 & 4) == 4) {
                    iComputeUInt64Size += CodedOutputStream.computeInt32Size(3, this.actionIndex);
                }
                for (int i2 = 0; i2 < this.pointers.size(); i2++) {
                    iComputeUInt64Size += CodedOutputStream.computeMessageSize(4, this.pointers.get(i2));
                }
                if ((this.bitField0 & 8) == 8) {
                    iComputeUInt64Size += CodedOutputStream.computeBoolSize(5, this.removedRedacted);
                }
                if ((this.bitField0 & 16) == 16) {
                    iComputeUInt64Size += CodedOutputStream.computeMessageSize(6, getRemovedBoundingBox());
                }
                int serializedSize = iComputeUInt64Size + this.unknownFields.getSerializedSize();
                this.memoizedSize = serializedSize;
                return serializedSize;
            }

            @Override // com.google.protobuf.AbstractMessage, com.google.protobuf.Message
            public boolean equals(Object obj) {
                if (obj == this) {
                    return true;
                }
                if (!(obj instanceof TouchEvent)) {
                    return super.equals(obj);
                }
                TouchEvent touchEvent = (TouchEvent) obj;
                boolean z = hasTimeOffsetNanos() == touchEvent.hasTimeOffsetNanos();
                if (hasTimeOffsetNanos()) {
                    z = z && getTimeOffsetNanos() == touchEvent.getTimeOffsetNanos();
                }
                boolean z2 = z && hasAction() == touchEvent.hasAction();
                if (hasAction()) {
                    z2 = z2 && this.action == touchEvent.action;
                }
                boolean z3 = z2 && hasActionIndex() == touchEvent.hasActionIndex();
                if (hasActionIndex()) {
                    z3 = z3 && getActionIndex() == touchEvent.getActionIndex();
                }
                boolean z4 = (z3 && getPointersList().equals(touchEvent.getPointersList())) && hasRemovedRedacted() == touchEvent.hasRemovedRedacted();
                if (hasRemovedRedacted()) {
                    z4 = z4 && getRemovedRedacted() == touchEvent.getRemovedRedacted();
                }
                boolean z5 = z4 && hasRemovedBoundingBox() == touchEvent.hasRemovedBoundingBox();
                if (hasRemovedBoundingBox()) {
                    z5 = z5 && getRemovedBoundingBox().equals(touchEvent.getRemovedBoundingBox());
                }
                return z5 && this.unknownFields.equals(touchEvent.unknownFields);
            }

            @Override // com.google.protobuf.AbstractMessage, com.google.protobuf.Message
            public int hashCode() {
                if (this.memoizedHashCode != 0) {
                    return this.memoizedHashCode;
                }
                int iHashCode = 779 + getDescriptor().hashCode();
                if (hasTimeOffsetNanos()) {
                    iHashCode = (((iHashCode * 37) + 1) * 53) + Internal.hashLong(getTimeOffsetNanos());
                }
                if (hasAction()) {
                    iHashCode = (((iHashCode * 37) + 2) * 53) + this.action;
                }
                if (hasActionIndex()) {
                    iHashCode = (((iHashCode * 37) + 3) * 53) + getActionIndex();
                }
                if (getPointersCount() > 0) {
                    iHashCode = (((iHashCode * 37) + 4) * 53) + getPointersList().hashCode();
                }
                if (hasRemovedRedacted()) {
                    iHashCode = (((iHashCode * 37) + 5) * 53) + Internal.hashBoolean(getRemovedRedacted());
                }
                if (hasRemovedBoundingBox()) {
                    iHashCode = (((iHashCode * 37) + 6) * 53) + getRemovedBoundingBox().hashCode();
                }
                int iHashCode2 = (iHashCode * 29) + this.unknownFields.hashCode();
                this.memoizedHashCode = iHashCode2;
                return iHashCode2;
            }

            @Override // com.google.protobuf.MessageLite, com.google.protobuf.Message
            public Builder newBuilderForType() {
                return newBuilder();
            }

            @Override // com.google.protobuf.MessageLite, com.google.protobuf.Message
            public Builder toBuilder() {
                return this == DEFAULT_INSTANCE ? new Builder() : new Builder().mergeFrom(this);
            }

            /* JADX INFO: Access modifiers changed from: protected */
            @Override // com.google.protobuf.GeneratedMessageV3
            public Builder newBuilderForType(GeneratedMessageV3.BuilderParent builderParent) {
                return new Builder(builderParent);
            }

            @Override // com.google.protobuf.GeneratedMessageV3, com.google.protobuf.MessageLite, com.google.protobuf.Message
            public Parser<TouchEvent> getParserForType() {
                return PARSER;
            }

            @Override // com.google.protobuf.MessageLiteOrBuilder, com.google.protobuf.MessageOrBuilder
            public TouchEvent getDefaultInstanceForType() {
                return DEFAULT_INSTANCE;
            }

            public enum Action implements ProtocolMessageEnum {
                DOWN(0),
                UP(1),
                MOVE(2),
                CANCEL(3),
                OUTSIDE(4),
                POINTER_DOWN(5),
                POINTER_UP(6);

                public static final int CANCEL_VALUE = 3;
                public static final int DOWN_VALUE = 0;
                public static final int MOVE_VALUE = 2;
                public static final int OUTSIDE_VALUE = 4;
                public static final int POINTER_DOWN_VALUE = 5;
                public static final int POINTER_UP_VALUE = 6;
                public static final int UP_VALUE = 1;
                private final int value;
                private static final Internal.EnumLiteMap<Action> internalValueMap = new Internal.EnumLiteMap<Action>() { // from class: com.android.systemui.statusbar.phone.nano.TouchAnalyticsProto.Session.TouchEvent.Action.1
                    @Override // com.google.protobuf.Internal.EnumLiteMap
                    public Action findValueByNumber(int i) {
                        return Action.forNumber(i);
                    }
                };
                private static final Action[] VALUES = values();

                Action(int i) {
                    this.value = i;
                }

                @Deprecated
                public static Action valueOf(int i) {
                    return forNumber(i);
                }

                public static Action forNumber(int i) {
                    switch (i) {
                        case 0:
                            return DOWN;
                        case 1:
                            return UP;
                        case 2:
                            return MOVE;
                        case 3:
                            return CANCEL;
                        case 4:
                            return OUTSIDE;
                        case 5:
                            return POINTER_DOWN;
                        case 6:
                            return POINTER_UP;
                        default:
                            return null;
                    }
                }

                public static Internal.EnumLiteMap<Action> internalGetValueMap() {
                    return internalValueMap;
                }

                public static final Descriptors.EnumDescriptor getDescriptor() {
                    return TouchEvent.getDescriptor().getEnumTypes().get(0);
                }

                public static Action valueOf(Descriptors.EnumValueDescriptor enumValueDescriptor) {
                    if (enumValueDescriptor.getType() != getDescriptor()) {
                        throw new IllegalArgumentException("EnumValueDescriptor is not for this type.");
                    }
                    return VALUES[enumValueDescriptor.getIndex()];
                }

                @Override // com.google.protobuf.ProtocolMessageEnum, com.google.protobuf.Internal.EnumLite
                public final int getNumber() {
                    return this.value;
                }

                @Override // com.google.protobuf.ProtocolMessageEnum
                public final Descriptors.EnumValueDescriptor getValueDescriptor() {
                    return getDescriptor().getValues().get(ordinal());
                }

                @Override // com.google.protobuf.ProtocolMessageEnum
                public final Descriptors.EnumDescriptor getDescriptorForType() {
                    return getDescriptor();
                }
            }

            public static final class BoundingBox extends GeneratedMessageV3 implements BoundingBoxOrBuilder {
                public static final int HEIGHT_FIELD_NUMBER = 2;
                public static final int WIDTH_FIELD_NUMBER = 1;
                private static final long serialVersionUID = 0;
                private int bitField0_;
                private float height_;
                private byte memoizedIsInitialized;
                private float width_;

                @Deprecated
                public static final Parser<BoundingBox> PARSER = new AbstractParser<BoundingBox>() { // from class: com.android.systemui.statusbar.phone.nano.TouchAnalyticsProto.Session.TouchEvent.BoundingBox.1
                    @Override // com.google.protobuf.Parser
                    public BoundingBox parsePartialFrom(CodedInputStream codedInputStream, ExtensionRegistryLite extensionRegistryLite) throws InvalidProtocolBufferException {
                        return new BoundingBox(codedInputStream, extensionRegistryLite);
                    }
                };
                private static final BoundingBox DEFAULT_INSTANCE = new BoundingBox();

                private BoundingBox(GeneratedMessageV3.Builder<?> builder) {
                    super(builder);
                    this.memoizedIsInitialized = (byte) -1;
                }

                private BoundingBox() {
                    this.memoizedIsInitialized = (byte) -1;
                    this.width_ = 0.0f;
                    this.height_ = 0.0f;
                }

                private BoundingBox(CodedInputStream codedInputStream, ExtensionRegistryLite extensionRegistryLite) throws InvalidProtocolBufferException {
                    this();
                    if (extensionRegistryLite == null) {
                        throw new NullPointerException();
                    }
                    UnknownFieldSet.Builder builderNewBuilder = UnknownFieldSet.newBuilder();
                    boolean z = false;
                    while (!z) {
                        try {
                            try {
                                int tag = codedInputStream.readTag();
                                if (tag != 0) {
                                    if (tag == 13) {
                                        this.bitField0_ |= 1;
                                        this.width_ = codedInputStream.readFloat();
                                    } else if (tag == 21) {
                                        this.bitField0_ |= 2;
                                        this.height_ = codedInputStream.readFloat();
                                    } else if (!parseUnknownField(codedInputStream, builderNewBuilder, extensionRegistryLite, tag)) {
                                    }
                                }
                                z = true;
                            } catch (InvalidProtocolBufferException e) {
                                throw e.setUnfinishedMessage(this);
                            } catch (IOException e2) {
                                throw new InvalidProtocolBufferException(e2).setUnfinishedMessage(this);
                            }
                        } catch (Throwable th) {
                            this.unknownFields = builderNewBuilder.build();
                            makeExtensionsImmutable();
                            throw th;
                        }
                    }
                    this.unknownFields = builderNewBuilder.build();
                    makeExtensionsImmutable();
                }

                public static final Descriptors.Descriptor getDescriptor() {
                    return TouchAnalyticsProto.internal_static_systemui_Session_TouchEvent_BoundingBox_descriptor;
                }

                public static BoundingBox parseFrom(ByteBuffer byteBuffer) throws InvalidProtocolBufferException {
                    return PARSER.parseFrom(byteBuffer);
                }

                public static BoundingBox parseFrom(ByteBuffer byteBuffer, ExtensionRegistryLite extensionRegistryLite) throws InvalidProtocolBufferException {
                    return PARSER.parseFrom(byteBuffer, extensionRegistryLite);
                }

                public static BoundingBox parseFrom(ByteString byteString) throws InvalidProtocolBufferException {
                    return PARSER.parseFrom(byteString);
                }

                public static BoundingBox parseFrom(ByteString byteString, ExtensionRegistryLite extensionRegistryLite) throws InvalidProtocolBufferException {
                    return PARSER.parseFrom(byteString, extensionRegistryLite);
                }

                public static BoundingBox parseFrom(byte[] bArr) throws InvalidProtocolBufferException {
                    return PARSER.parseFrom(bArr);
                }

                public static BoundingBox parseFrom(byte[] bArr, ExtensionRegistryLite extensionRegistryLite) throws InvalidProtocolBufferException {
                    return PARSER.parseFrom(bArr, extensionRegistryLite);
                }

                public static BoundingBox parseFrom(InputStream inputStream) throws IOException {
                    return (BoundingBox) GeneratedMessageV3.parseWithIOException(PARSER, inputStream);
                }

                public static BoundingBox parseFrom(InputStream inputStream, ExtensionRegistryLite extensionRegistryLite) throws IOException {
                    return (BoundingBox) GeneratedMessageV3.parseWithIOException(PARSER, inputStream, extensionRegistryLite);
                }

                public static BoundingBox parseDelimitedFrom(InputStream inputStream) throws IOException {
                    return (BoundingBox) GeneratedMessageV3.parseDelimitedWithIOException(PARSER, inputStream);
                }

                public static BoundingBox parseDelimitedFrom(InputStream inputStream, ExtensionRegistryLite extensionRegistryLite) throws IOException {
                    return (BoundingBox) GeneratedMessageV3.parseDelimitedWithIOException(PARSER, inputStream, extensionRegistryLite);
                }

                public static BoundingBox parseFrom(CodedInputStream codedInputStream) throws IOException {
                    return (BoundingBox) GeneratedMessageV3.parseWithIOException(PARSER, codedInputStream);
                }

                public static BoundingBox parseFrom(CodedInputStream codedInputStream, ExtensionRegistryLite extensionRegistryLite) throws IOException {
                    return (BoundingBox) GeneratedMessageV3.parseWithIOException(PARSER, codedInputStream, extensionRegistryLite);
                }

                public static Builder newBuilder() {
                    return DEFAULT_INSTANCE.toBuilder();
                }

                public static Builder newBuilder(BoundingBox boundingBox) {
                    return DEFAULT_INSTANCE.toBuilder().mergeFrom(boundingBox);
                }

                public static BoundingBox getDefaultInstance() {
                    return DEFAULT_INSTANCE;
                }

                public static Parser<BoundingBox> parser() {
                    return PARSER;
                }

                @Override // com.google.protobuf.GeneratedMessageV3, com.google.protobuf.MessageOrBuilder
                public final UnknownFieldSet getUnknownFields() {
                    return this.unknownFields;
                }

                @Override // com.google.protobuf.GeneratedMessageV3
                protected GeneratedMessageV3.FieldAccessorTable internalGetFieldAccessorTable() {
                    return TouchAnalyticsProto.internal_static_systemui_Session_TouchEvent_BoundingBox_fieldAccessorTable.ensureFieldAccessorsInitialized(BoundingBox.class, Builder.class);
                }

                @Override // com.android.systemui.statusbar.phone.nano.TouchAnalyticsProto.Session.TouchEvent.BoundingBoxOrBuilder
                public boolean hasWidth() {
                    return (this.bitField0_ & 1) == 1;
                }

                @Override // com.android.systemui.statusbar.phone.nano.TouchAnalyticsProto.Session.TouchEvent.BoundingBoxOrBuilder
                public float getWidth() {
                    return this.width_;
                }

                @Override // com.android.systemui.statusbar.phone.nano.TouchAnalyticsProto.Session.TouchEvent.BoundingBoxOrBuilder
                public boolean hasHeight() {
                    return (this.bitField0_ & 2) == 2;
                }

                @Override // com.android.systemui.statusbar.phone.nano.TouchAnalyticsProto.Session.TouchEvent.BoundingBoxOrBuilder
                public float getHeight() {
                    return this.height_;
                }

                @Override // com.google.protobuf.GeneratedMessageV3, com.google.protobuf.AbstractMessage, com.google.protobuf.MessageLiteOrBuilder
                public final boolean isInitialized() {
                    byte b = this.memoizedIsInitialized;
                    if (b == 1) {
                        return true;
                    }
                    if (b == 0) {
                        return false;
                    }
                    this.memoizedIsInitialized = (byte) 1;
                    return true;
                }

                @Override // com.google.protobuf.GeneratedMessageV3, com.google.protobuf.AbstractMessage, com.google.protobuf.MessageLite
                public void writeTo(CodedOutputStream codedOutputStream) throws IOException {
                    if ((this.bitField0_ & 1) == 1) {
                        codedOutputStream.writeFloat(1, this.width_);
                    }
                    if ((this.bitField0_ & 2) == 2) {
                        codedOutputStream.writeFloat(2, this.height_);
                    }
                    this.unknownFields.writeTo(codedOutputStream);
                }

                @Override // com.google.protobuf.GeneratedMessageV3, com.google.protobuf.AbstractMessage, com.google.protobuf.MessageLite
                public int getSerializedSize() {
                    int i = this.memoizedSize;
                    if (i != -1) {
                        return i;
                    }
                    int iComputeFloatSize = (this.bitField0_ & 1) == 1 ? 0 + CodedOutputStream.computeFloatSize(1, this.width_) : 0;
                    if ((this.bitField0_ & 2) == 2) {
                        iComputeFloatSize += CodedOutputStream.computeFloatSize(2, this.height_);
                    }
                    int serializedSize = iComputeFloatSize + this.unknownFields.getSerializedSize();
                    this.memoizedSize = serializedSize;
                    return serializedSize;
                }

                @Override // com.google.protobuf.AbstractMessage, com.google.protobuf.Message
                public boolean equals(Object obj) {
                    if (obj == this) {
                        return true;
                    }
                    if (!(obj instanceof BoundingBox)) {
                        return super.equals(obj);
                    }
                    BoundingBox boundingBox = (BoundingBox) obj;
                    boolean z = hasWidth() == boundingBox.hasWidth();
                    if (hasWidth()) {
                        z = z && Float.floatToIntBits(getWidth()) == Float.floatToIntBits(boundingBox.getWidth());
                    }
                    boolean z2 = z && hasHeight() == boundingBox.hasHeight();
                    if (hasHeight()) {
                        z2 = z2 && Float.floatToIntBits(getHeight()) == Float.floatToIntBits(boundingBox.getHeight());
                    }
                    return z2 && this.unknownFields.equals(boundingBox.unknownFields);
                }

                @Override // com.google.protobuf.AbstractMessage, com.google.protobuf.Message
                public int hashCode() {
                    if (this.memoizedHashCode != 0) {
                        return this.memoizedHashCode;
                    }
                    int iHashCode = 779 + getDescriptor().hashCode();
                    if (hasWidth()) {
                        iHashCode = (((iHashCode * 37) + 1) * 53) + Float.floatToIntBits(getWidth());
                    }
                    if (hasHeight()) {
                        iHashCode = (((iHashCode * 37) + 2) * 53) + Float.floatToIntBits(getHeight());
                    }
                    int iHashCode2 = (iHashCode * 29) + this.unknownFields.hashCode();
                    this.memoizedHashCode = iHashCode2;
                    return iHashCode2;
                }

                @Override // com.google.protobuf.MessageLite, com.google.protobuf.Message
                public Builder newBuilderForType() {
                    return newBuilder();
                }

                @Override // com.google.protobuf.MessageLite, com.google.protobuf.Message
                public Builder toBuilder() {
                    return this == DEFAULT_INSTANCE ? new Builder() : new Builder().mergeFrom(this);
                }

                /* JADX INFO: Access modifiers changed from: protected */
                @Override // com.google.protobuf.GeneratedMessageV3
                public Builder newBuilderForType(GeneratedMessageV3.BuilderParent builderParent) {
                    return new Builder(builderParent);
                }

                @Override // com.google.protobuf.GeneratedMessageV3, com.google.protobuf.MessageLite, com.google.protobuf.Message
                public Parser<BoundingBox> getParserForType() {
                    return PARSER;
                }

                @Override // com.google.protobuf.MessageLiteOrBuilder, com.google.protobuf.MessageOrBuilder
                public BoundingBox getDefaultInstanceForType() {
                    return DEFAULT_INSTANCE;
                }

                public static final class Builder extends GeneratedMessageV3.Builder<Builder> implements BoundingBoxOrBuilder {
                    private int bitField0_;
                    private float height_;
                    private float width_;

                    @Override // com.google.protobuf.GeneratedMessageV3.Builder, com.google.protobuf.MessageLiteOrBuilder
                    public final boolean isInitialized() {
                        return true;
                    }

                    private Builder() {
                        maybeForceBuilderInitialization();
                    }

                    private Builder(GeneratedMessageV3.BuilderParent builderParent) {
                        super(builderParent);
                        maybeForceBuilderInitialization();
                    }

                    public static final Descriptors.Descriptor getDescriptor() {
                        return TouchAnalyticsProto.internal_static_systemui_Session_TouchEvent_BoundingBox_descriptor;
                    }

                    @Override // com.google.protobuf.GeneratedMessageV3.Builder
                    protected GeneratedMessageV3.FieldAccessorTable internalGetFieldAccessorTable() {
                        return TouchAnalyticsProto.internal_static_systemui_Session_TouchEvent_BoundingBox_fieldAccessorTable.ensureFieldAccessorsInitialized(BoundingBox.class, Builder.class);
                    }

                    private void maybeForceBuilderInitialization() {
                        boolean unused = BoundingBox.alwaysUseFieldBuilders;
                    }

                    @Override // com.google.protobuf.GeneratedMessageV3.Builder, com.google.protobuf.AbstractMessage.Builder, com.google.protobuf.MessageLite.Builder, com.google.protobuf.Message.Builder
                    public Builder clear() {
                        super.clear();
                        this.width_ = 0.0f;
                        this.bitField0_ &= -2;
                        this.height_ = 0.0f;
                        this.bitField0_ &= -3;
                        return this;
                    }

                    @Override // com.google.protobuf.GeneratedMessageV3.Builder, com.google.protobuf.Message.Builder, com.google.protobuf.MessageOrBuilder
                    public Descriptors.Descriptor getDescriptorForType() {
                        return TouchAnalyticsProto.internal_static_systemui_Session_TouchEvent_BoundingBox_descriptor;
                    }

                    @Override // com.google.protobuf.MessageLiteOrBuilder, com.google.protobuf.MessageOrBuilder
                    public BoundingBox getDefaultInstanceForType() {
                        return BoundingBox.getDefaultInstance();
                    }

                    @Override // com.google.protobuf.MessageLite.Builder, com.google.protobuf.Message.Builder
                    public BoundingBox build() {
                        BoundingBox boundingBoxBuildPartial = buildPartial();
                        if (boundingBoxBuildPartial.isInitialized()) {
                            return boundingBoxBuildPartial;
                        }
                        throw newUninitializedMessageException((Message) boundingBoxBuildPartial);
                    }

                    @Override // com.google.protobuf.MessageLite.Builder, com.google.protobuf.Message.Builder
                    public BoundingBox buildPartial() {
                        BoundingBox boundingBox = new BoundingBox(this);
                        int i = this.bitField0_;
                        int i2 = (i & 1) != 1 ? 0 : 1;
                        boundingBox.width_ = this.width_;
                        if ((i & 2) == 2) {
                            i2 |= 2;
                        }
                        boundingBox.height_ = this.height_;
                        boundingBox.bitField0_ = i2;
                        onBuilt();
                        return boundingBox;
                    }

                    @Override // com.google.protobuf.GeneratedMessageV3.Builder, com.google.protobuf.AbstractMessage.Builder, com.google.protobuf.AbstractMessageLite.Builder
                    /* JADX INFO: renamed from: clone */
                    public Builder mo26clone() {
                        return (Builder) super.mo26clone();
                    }

                    @Override // com.google.protobuf.GeneratedMessageV3.Builder, com.google.protobuf.Message.Builder
                    public Builder setField(Descriptors.FieldDescriptor fieldDescriptor, Object obj) {
                        return (Builder) super.setField(fieldDescriptor, obj);
                    }

                    @Override // com.google.protobuf.GeneratedMessageV3.Builder, com.google.protobuf.Message.Builder
                    public Builder clearField(Descriptors.FieldDescriptor fieldDescriptor) {
                        return (Builder) super.clearField(fieldDescriptor);
                    }

                    @Override // com.google.protobuf.GeneratedMessageV3.Builder, com.google.protobuf.AbstractMessage.Builder, com.google.protobuf.Message.Builder
                    public Builder clearOneof(Descriptors.OneofDescriptor oneofDescriptor) {
                        return (Builder) super.clearOneof(oneofDescriptor);
                    }

                    @Override // com.google.protobuf.GeneratedMessageV3.Builder, com.google.protobuf.Message.Builder
                    public Builder setRepeatedField(Descriptors.FieldDescriptor fieldDescriptor, int i, Object obj) {
                        return (Builder) super.setRepeatedField(fieldDescriptor, i, obj);
                    }

                    @Override // com.google.protobuf.GeneratedMessageV3.Builder, com.google.protobuf.Message.Builder
                    public Builder addRepeatedField(Descriptors.FieldDescriptor fieldDescriptor, Object obj) {
                        return (Builder) super.addRepeatedField(fieldDescriptor, obj);
                    }

                    @Override // com.google.protobuf.AbstractMessage.Builder, com.google.protobuf.Message.Builder
                    public Builder mergeFrom(Message message) {
                        if (message instanceof BoundingBox) {
                            return mergeFrom((BoundingBox) message);
                        }
                        super.mergeFrom(message);
                        return this;
                    }

                    public Builder mergeFrom(BoundingBox boundingBox) {
                        if (boundingBox == BoundingBox.getDefaultInstance()) {
                            return this;
                        }
                        if (boundingBox.hasWidth()) {
                            setWidth(boundingBox.getWidth());
                        }
                        if (boundingBox.hasHeight()) {
                            setHeight(boundingBox.getHeight());
                        }
                        mergeUnknownFields(boundingBox.unknownFields);
                        onChanged();
                        return this;
                    }

                    /* JADX WARN: Code duplicated, block: B:16:0x0021  */
                    @Override // com.google.protobuf.AbstractMessage.Builder, com.google.protobuf.AbstractMessageLite.Builder, com.google.protobuf.MessageLite.Builder, com.google.protobuf.Message.Builder
                    public Builder mergeFrom(CodedInputStream codedInputStream, ExtensionRegistryLite extensionRegistryLite) throws Throwable {
                        BoundingBox boundingBox = null;
                        try {
                            try {
                                BoundingBox partialFrom = BoundingBox.PARSER.parsePartialFrom(codedInputStream, extensionRegistryLite);
                                if (partialFrom != null) {
                                    mergeFrom(partialFrom);
                                }
                                return this;
                            } catch (Throwable th) {
                                th = th;
                                if (boundingBox != null) {
                                    mergeFrom(boundingBox);
                                }
                                throw th;
                            }
                        } catch (InvalidProtocolBufferException e) {
                            BoundingBox boundingBox2 = (BoundingBox) e.getUnfinishedMessage();
                            try {
                                throw e.unwrapIOException();
                            } catch (Throwable th2) {
                                th = th2;
                                boundingBox = boundingBox2;
                                if (boundingBox != null) {
                                    mergeFrom(boundingBox);
                                }
                                throw th;
                            }
                        }
                    }

                    @Override // com.android.systemui.statusbar.phone.nano.TouchAnalyticsProto.Session.TouchEvent.BoundingBoxOrBuilder
                    public boolean hasWidth() {
                        return (this.bitField0_ & 1) == 1;
                    }

                    @Override // com.android.systemui.statusbar.phone.nano.TouchAnalyticsProto.Session.TouchEvent.BoundingBoxOrBuilder
                    public float getWidth() {
                        return this.width_;
                    }

                    public Builder setWidth(float f) {
                        this.bitField0_ |= 1;
                        this.width_ = f;
                        onChanged();
                        return this;
                    }

                    public Builder clearWidth() {
                        this.bitField0_ &= -2;
                        this.width_ = 0.0f;
                        onChanged();
                        return this;
                    }

                    @Override // com.android.systemui.statusbar.phone.nano.TouchAnalyticsProto.Session.TouchEvent.BoundingBoxOrBuilder
                    public boolean hasHeight() {
                        return (this.bitField0_ & 2) == 2;
                    }

                    @Override // com.android.systemui.statusbar.phone.nano.TouchAnalyticsProto.Session.TouchEvent.BoundingBoxOrBuilder
                    public float getHeight() {
                        return this.height_;
                    }

                    public Builder setHeight(float f) {
                        this.bitField0_ |= 2;
                        this.height_ = f;
                        onChanged();
                        return this;
                    }

                    public Builder clearHeight() {
                        this.bitField0_ &= -3;
                        this.height_ = 0.0f;
                        onChanged();
                        return this;
                    }

                    @Override // com.google.protobuf.GeneratedMessageV3.Builder, com.google.protobuf.Message.Builder
                    public final Builder setUnknownFields(UnknownFieldSet unknownFieldSet) {
                        return (Builder) super.setUnknownFields(unknownFieldSet);
                    }

                    @Override // com.google.protobuf.GeneratedMessageV3.Builder, com.google.protobuf.AbstractMessage.Builder, com.google.protobuf.Message.Builder
                    public final Builder mergeUnknownFields(UnknownFieldSet unknownFieldSet) {
                        return (Builder) super.mergeUnknownFields(unknownFieldSet);
                    }
                }
            }

            public static final class Pointer extends GeneratedMessageV3 implements PointerOrBuilder {
                public static final int ID_FIELD_NUMBER = 5;
                public static final int PRESSURE_FIELD_NUMBER = 4;
                public static final int REMOVED_BOUNDINGBOX_FIELD_NUMBER = 7;
                public static final int REMOVED_LENGTH_FIELD_NUMBER = 6;
                public static final int SIZE_FIELD_NUMBER = 3;
                public static final int X_FIELD_NUMBER = 1;
                public static final int Y_FIELD_NUMBER = 2;
                private static final long serialVersionUID = 0;
                public int bitField0;
                public int id;
                public byte memoizedIsInitialized;
                public float pressure;
                public BoundingBox removedBoundingBox;
                public float removedLength;
                public float size;
                public float x;
                public float y;

                @Deprecated
                public static final Parser<Pointer> PARSER = new AbstractParser<Pointer>() { // from class: com.android.systemui.statusbar.phone.nano.TouchAnalyticsProto.Session.TouchEvent.Pointer.1
                    @Override // com.google.protobuf.Parser
                    public Pointer parsePartialFrom(CodedInputStream codedInputStream, ExtensionRegistryLite extensionRegistryLite) throws InvalidProtocolBufferException {
                        return new Pointer(codedInputStream, extensionRegistryLite);
                    }
                };
                private static final Pointer DEFAULT_INSTANCE = new Pointer();

                private Pointer(GeneratedMessageV3.Builder<?> builder) {
                    super(builder);
                    this.memoizedIsInitialized = (byte) -1;
                }

                public Pointer() {
                    this.memoizedIsInitialized = (byte) -1;
                    this.x = 0.0f;
                    this.y = 0.0f;
                    this.size = 0.0f;
                    this.pressure = 0.0f;
                    this.id = 0;
                    this.removedLength = 0.0f;
                }

                public Pointer(CodedInputStream codedInputStream, ExtensionRegistryLite extensionRegistryLite) throws InvalidProtocolBufferException {
                    this();
                    if (extensionRegistryLite == null) {
                        throw new NullPointerException();
                    }
                    UnknownFieldSet.Builder builderNewBuilder = UnknownFieldSet.newBuilder();
                    boolean z = false;
                    while (!z) {
                        try {
                            try {
                                int tag = codedInputStream.readTag();
                                if (tag != 0) {
                                    if (tag == 13) {
                                        this.bitField0 |= 1;
                                        this.x = codedInputStream.readFloat();
                                    } else if (tag == 21) {
                                        this.bitField0 |= 2;
                                        this.y = codedInputStream.readFloat();
                                    } else if (tag == 29) {
                                        this.bitField0 |= 4;
                                        this.size = codedInputStream.readFloat();
                                    } else if (tag == 37) {
                                        this.bitField0 |= 8;
                                        this.pressure = codedInputStream.readFloat();
                                    } else if (tag == 40) {
                                        this.bitField0 |= 16;
                                        this.id = codedInputStream.readInt32();
                                    } else if (tag == 53) {
                                        this.bitField0 |= 32;
                                        this.removedLength = codedInputStream.readFloat();
                                    } else if (tag == 58) {
                                        BoundingBox.Builder builder = (this.bitField0 & 64) == 64 ? this.removedBoundingBox.toBuilder() : null;
                                        this.removedBoundingBox = (BoundingBox) codedInputStream.readMessage(BoundingBox.PARSER, extensionRegistryLite);
                                        if (builder != null) {
                                            builder.mergeFrom(this.removedBoundingBox);
                                            this.removedBoundingBox = builder.buildPartial();
                                        }
                                        this.bitField0 |= 64;
                                    } else if (!parseUnknownField(codedInputStream, builderNewBuilder, extensionRegistryLite, tag)) {
                                    }
                                }
                                z = true;
                            } catch (InvalidProtocolBufferException e) {
                                throw e.setUnfinishedMessage(this);
                            } catch (IOException e2) {
                                throw new InvalidProtocolBufferException(e2).setUnfinishedMessage(this);
                            }
                        } catch (Throwable th) {
                            this.unknownFields = builderNewBuilder.build();
                            makeExtensionsImmutable();
                            throw th;
                        }
                    }
                    this.unknownFields = builderNewBuilder.build();
                    makeExtensionsImmutable();
                }

                public static final Descriptors.Descriptor getDescriptor() {
                    return TouchAnalyticsProto.internal_static_systemui_Session_TouchEvent_Pointer_descriptor;
                }

                public static Pointer parseFrom(ByteBuffer byteBuffer) throws InvalidProtocolBufferException {
                    return PARSER.parseFrom(byteBuffer);
                }

                public static Pointer parseFrom(ByteBuffer byteBuffer, ExtensionRegistryLite extensionRegistryLite) throws InvalidProtocolBufferException {
                    return PARSER.parseFrom(byteBuffer, extensionRegistryLite);
                }

                public static Pointer parseFrom(ByteString byteString) throws InvalidProtocolBufferException {
                    return PARSER.parseFrom(byteString);
                }

                public static Pointer parseFrom(ByteString byteString, ExtensionRegistryLite extensionRegistryLite) throws InvalidProtocolBufferException {
                    return PARSER.parseFrom(byteString, extensionRegistryLite);
                }

                public static Pointer parseFrom(byte[] bArr) throws InvalidProtocolBufferException {
                    return PARSER.parseFrom(bArr);
                }

                public static Pointer parseFrom(byte[] bArr, ExtensionRegistryLite extensionRegistryLite) throws InvalidProtocolBufferException {
                    return PARSER.parseFrom(bArr, extensionRegistryLite);
                }

                public static Pointer parseFrom(InputStream inputStream) throws IOException {
                    return (Pointer) GeneratedMessageV3.parseWithIOException(PARSER, inputStream);
                }

                public static Pointer parseFrom(InputStream inputStream, ExtensionRegistryLite extensionRegistryLite) throws IOException {
                    return (Pointer) GeneratedMessageV3.parseWithIOException(PARSER, inputStream, extensionRegistryLite);
                }

                public static Pointer parseDelimitedFrom(InputStream inputStream) throws IOException {
                    return (Pointer) GeneratedMessageV3.parseDelimitedWithIOException(PARSER, inputStream);
                }

                public static Pointer parseDelimitedFrom(InputStream inputStream, ExtensionRegistryLite extensionRegistryLite) throws IOException {
                    return (Pointer) GeneratedMessageV3.parseDelimitedWithIOException(PARSER, inputStream, extensionRegistryLite);
                }

                public static Pointer parseFrom(CodedInputStream codedInputStream) throws IOException {
                    return (Pointer) GeneratedMessageV3.parseWithIOException(PARSER, codedInputStream);
                }

                public static Pointer parseFrom(CodedInputStream codedInputStream, ExtensionRegistryLite extensionRegistryLite) throws IOException {
                    return (Pointer) GeneratedMessageV3.parseWithIOException(PARSER, codedInputStream, extensionRegistryLite);
                }

                public static Builder newBuilder() {
                    return DEFAULT_INSTANCE.toBuilder();
                }

                public static Builder newBuilder(Pointer pointer) {
                    return DEFAULT_INSTANCE.toBuilder().mergeFrom(pointer);
                }

                public static Pointer getDefaultInstance() {
                    return DEFAULT_INSTANCE;
                }

                public static Parser<Pointer> parser() {
                    return PARSER;
                }

                @Override // com.google.protobuf.GeneratedMessageV3, com.google.protobuf.MessageOrBuilder
                public final UnknownFieldSet getUnknownFields() {
                    return this.unknownFields;
                }

                @Override // com.google.protobuf.GeneratedMessageV3
                protected GeneratedMessageV3.FieldAccessorTable internalGetFieldAccessorTable() {
                    return TouchAnalyticsProto.internal_static_systemui_Session_TouchEvent_Pointer_fieldAccessorTable.ensureFieldAccessorsInitialized(Pointer.class, Builder.class);
                }

                @Override // com.android.systemui.statusbar.phone.nano.TouchAnalyticsProto.Session.TouchEvent.PointerOrBuilder
                public boolean hasX() {
                    return (this.bitField0 & 1) == 1;
                }

                @Override // com.android.systemui.statusbar.phone.nano.TouchAnalyticsProto.Session.TouchEvent.PointerOrBuilder
                public float getX() {
                    return this.x;
                }

                @Override // com.android.systemui.statusbar.phone.nano.TouchAnalyticsProto.Session.TouchEvent.PointerOrBuilder
                public boolean hasY() {
                    return (this.bitField0 & 2) == 2;
                }

                @Override // com.android.systemui.statusbar.phone.nano.TouchAnalyticsProto.Session.TouchEvent.PointerOrBuilder
                public float getY() {
                    return this.y;
                }

                @Override // com.android.systemui.statusbar.phone.nano.TouchAnalyticsProto.Session.TouchEvent.PointerOrBuilder
                public boolean hasSize() {
                    return (this.bitField0 & 4) == 4;
                }

                @Override // com.android.systemui.statusbar.phone.nano.TouchAnalyticsProto.Session.TouchEvent.PointerOrBuilder
                public float getSize() {
                    return this.size;
                }

                @Override // com.android.systemui.statusbar.phone.nano.TouchAnalyticsProto.Session.TouchEvent.PointerOrBuilder
                public boolean hasPressure() {
                    return (this.bitField0 & 8) == 8;
                }

                @Override // com.android.systemui.statusbar.phone.nano.TouchAnalyticsProto.Session.TouchEvent.PointerOrBuilder
                public float getPressure() {
                    return this.pressure;
                }

                @Override // com.android.systemui.statusbar.phone.nano.TouchAnalyticsProto.Session.TouchEvent.PointerOrBuilder
                public boolean hasId() {
                    return (this.bitField0 & 16) == 16;
                }

                @Override // com.android.systemui.statusbar.phone.nano.TouchAnalyticsProto.Session.TouchEvent.PointerOrBuilder
                public int getId() {
                    return this.id;
                }

                @Override // com.android.systemui.statusbar.phone.nano.TouchAnalyticsProto.Session.TouchEvent.PointerOrBuilder
                public boolean hasRemovedLength() {
                    return (this.bitField0 & 32) == 32;
                }

                @Override // com.android.systemui.statusbar.phone.nano.TouchAnalyticsProto.Session.TouchEvent.PointerOrBuilder
                public float getRemovedLength() {
                    return this.removedLength;
                }

                @Override // com.android.systemui.statusbar.phone.nano.TouchAnalyticsProto.Session.TouchEvent.PointerOrBuilder
                public boolean hasRemovedBoundingBox() {
                    return (this.bitField0 & 64) == 64;
                }

                @Override // com.android.systemui.statusbar.phone.nano.TouchAnalyticsProto.Session.TouchEvent.PointerOrBuilder
                public BoundingBox getRemovedBoundingBox() {
                    BoundingBox boundingBox = this.removedBoundingBox;
                    return boundingBox == null ? BoundingBox.getDefaultInstance() : boundingBox;
                }

                @Override // com.android.systemui.statusbar.phone.nano.TouchAnalyticsProto.Session.TouchEvent.PointerOrBuilder
                public BoundingBoxOrBuilder getRemovedBoundingBoxOrBuilder() {
                    BoundingBox boundingBox = this.removedBoundingBox;
                    return boundingBox == null ? BoundingBox.getDefaultInstance() : boundingBox;
                }

                @Override // com.google.protobuf.GeneratedMessageV3, com.google.protobuf.AbstractMessage, com.google.protobuf.MessageLiteOrBuilder
                public final boolean isInitialized() {
                    byte b = this.memoizedIsInitialized;
                    if (b == 1) {
                        return true;
                    }
                    if (b == 0) {
                        return false;
                    }
                    this.memoizedIsInitialized = (byte) 1;
                    return true;
                }

                @Override // com.google.protobuf.GeneratedMessageV3, com.google.protobuf.AbstractMessage, com.google.protobuf.MessageLite
                public void writeTo(CodedOutputStream codedOutputStream) throws IOException {
                    if ((this.bitField0 & 1) == 1) {
                        codedOutputStream.writeFloat(1, this.x);
                    }
                    if ((this.bitField0 & 2) == 2) {
                        codedOutputStream.writeFloat(2, this.y);
                    }
                    if ((this.bitField0 & 4) == 4) {
                        codedOutputStream.writeFloat(3, this.size);
                    }
                    if ((this.bitField0 & 8) == 8) {
                        codedOutputStream.writeFloat(4, this.pressure);
                    }
                    if ((this.bitField0 & 16) == 16) {
                        codedOutputStream.writeInt32(5, this.id);
                    }
                    if ((this.bitField0 & 32) == 32) {
                        codedOutputStream.writeFloat(6, this.removedLength);
                    }
                    if ((this.bitField0 & 64) == 64) {
                        codedOutputStream.writeMessage(7, getRemovedBoundingBox());
                    }
                    this.unknownFields.writeTo(codedOutputStream);
                }

                @Override // com.google.protobuf.GeneratedMessageV3, com.google.protobuf.AbstractMessage, com.google.protobuf.MessageLite
                public int getSerializedSize() {
                    int i = this.memoizedSize;
                    if (i != -1) {
                        return i;
                    }
                    int iComputeFloatSize = (this.bitField0 & 1) == 1 ? 0 + CodedOutputStream.computeFloatSize(1, this.x) : 0;
                    if ((this.bitField0 & 2) == 2) {
                        iComputeFloatSize += CodedOutputStream.computeFloatSize(2, this.y);
                    }
                    if ((this.bitField0 & 4) == 4) {
                        iComputeFloatSize += CodedOutputStream.computeFloatSize(3, this.size);
                    }
                    if ((this.bitField0 & 8) == 8) {
                        iComputeFloatSize += CodedOutputStream.computeFloatSize(4, this.pressure);
                    }
                    if ((this.bitField0 & 16) == 16) {
                        iComputeFloatSize += CodedOutputStream.computeInt32Size(5, this.id);
                    }
                    if ((this.bitField0 & 32) == 32) {
                        iComputeFloatSize += CodedOutputStream.computeFloatSize(6, this.removedLength);
                    }
                    if ((this.bitField0 & 64) == 64) {
                        iComputeFloatSize += CodedOutputStream.computeMessageSize(7, getRemovedBoundingBox());
                    }
                    int serializedSize = iComputeFloatSize + this.unknownFields.getSerializedSize();
                    this.memoizedSize = serializedSize;
                    return serializedSize;
                }

                @Override // com.google.protobuf.AbstractMessage, com.google.protobuf.Message
                public boolean equals(Object obj) {
                    if (obj == this) {
                        return true;
                    }
                    if (!(obj instanceof Pointer)) {
                        return super.equals(obj);
                    }
                    Pointer pointer = (Pointer) obj;
                    boolean z = hasX() == pointer.hasX();
                    if (hasX()) {
                        z = z && Float.floatToIntBits(getX()) == Float.floatToIntBits(pointer.getX());
                    }
                    boolean z2 = z && hasY() == pointer.hasY();
                    if (hasY()) {
                        z2 = z2 && Float.floatToIntBits(getY()) == Float.floatToIntBits(pointer.getY());
                    }
                    boolean z3 = z2 && hasSize() == pointer.hasSize();
                    if (hasSize()) {
                        z3 = z3 && Float.floatToIntBits(getSize()) == Float.floatToIntBits(pointer.getSize());
                    }
                    boolean z4 = z3 && hasPressure() == pointer.hasPressure();
                    if (hasPressure()) {
                        z4 = z4 && Float.floatToIntBits(getPressure()) == Float.floatToIntBits(pointer.getPressure());
                    }
                    boolean z5 = z4 && hasId() == pointer.hasId();
                    if (hasId()) {
                        z5 = z5 && getId() == pointer.getId();
                    }
                    boolean z6 = z5 && hasRemovedLength() == pointer.hasRemovedLength();
                    if (hasRemovedLength()) {
                        z6 = z6 && Float.floatToIntBits(getRemovedLength()) == Float.floatToIntBits(pointer.getRemovedLength());
                    }
                    boolean z7 = z6 && hasRemovedBoundingBox() == pointer.hasRemovedBoundingBox();
                    if (hasRemovedBoundingBox()) {
                        z7 = z7 && getRemovedBoundingBox().equals(pointer.getRemovedBoundingBox());
                    }
                    return z7 && this.unknownFields.equals(pointer.unknownFields);
                }

                @Override // com.google.protobuf.AbstractMessage, com.google.protobuf.Message
                public int hashCode() {
                    if (this.memoizedHashCode != 0) {
                        return this.memoizedHashCode;
                    }
                    int iHashCode = 779 + getDescriptor().hashCode();
                    if (hasX()) {
                        iHashCode = (((iHashCode * 37) + 1) * 53) + Float.floatToIntBits(getX());
                    }
                    if (hasY()) {
                        iHashCode = (((iHashCode * 37) + 2) * 53) + Float.floatToIntBits(getY());
                    }
                    if (hasSize()) {
                        iHashCode = (((iHashCode * 37) + 3) * 53) + Float.floatToIntBits(getSize());
                    }
                    if (hasPressure()) {
                        iHashCode = (((iHashCode * 37) + 4) * 53) + Float.floatToIntBits(getPressure());
                    }
                    if (hasId()) {
                        iHashCode = (((iHashCode * 37) + 5) * 53) + getId();
                    }
                    if (hasRemovedLength()) {
                        iHashCode = (((iHashCode * 37) + 6) * 53) + Float.floatToIntBits(getRemovedLength());
                    }
                    if (hasRemovedBoundingBox()) {
                        iHashCode = (((iHashCode * 37) + 7) * 53) + getRemovedBoundingBox().hashCode();
                    }
                    int iHashCode2 = (iHashCode * 29) + this.unknownFields.hashCode();
                    this.memoizedHashCode = iHashCode2;
                    return iHashCode2;
                }

                @Override // com.google.protobuf.MessageLite, com.google.protobuf.Message
                public Builder newBuilderForType() {
                    return newBuilder();
                }

                @Override // com.google.protobuf.MessageLite, com.google.protobuf.Message
                public Builder toBuilder() {
                    return this == DEFAULT_INSTANCE ? new Builder() : new Builder().mergeFrom(this);
                }

                /* JADX INFO: Access modifiers changed from: protected */
                @Override // com.google.protobuf.GeneratedMessageV3
                public Builder newBuilderForType(GeneratedMessageV3.BuilderParent builderParent) {
                    return new Builder(builderParent);
                }

                @Override // com.google.protobuf.GeneratedMessageV3, com.google.protobuf.MessageLite, com.google.protobuf.Message
                public Parser<Pointer> getParserForType() {
                    return PARSER;
                }

                @Override // com.google.protobuf.MessageLiteOrBuilder, com.google.protobuf.MessageOrBuilder
                public Pointer getDefaultInstanceForType() {
                    return DEFAULT_INSTANCE;
                }

                public static final class Builder extends GeneratedMessageV3.Builder<Builder> implements PointerOrBuilder {
                    private int bitField0_;
                    private int id_;
                    private float pressure_;
                    private SingleFieldBuilderV3<BoundingBox, BoundingBox.Builder, BoundingBoxOrBuilder> removedBoundingBoxBuilder_;
                    private BoundingBox removedBoundingBox_;
                    private float removedLength_;
                    private float size_;
                    private float x_;
                    private float y_;

                    @Override // com.google.protobuf.GeneratedMessageV3.Builder, com.google.protobuf.MessageLiteOrBuilder
                    public final boolean isInitialized() {
                        return true;
                    }

                    private Builder() {
                        this.removedBoundingBox_ = null;
                        maybeForceBuilderInitialization();
                    }

                    private Builder(GeneratedMessageV3.BuilderParent builderParent) {
                        super(builderParent);
                        this.removedBoundingBox_ = null;
                        maybeForceBuilderInitialization();
                    }

                    public static final Descriptors.Descriptor getDescriptor() {
                        return TouchAnalyticsProto.internal_static_systemui_Session_TouchEvent_Pointer_descriptor;
                    }

                    @Override // com.google.protobuf.GeneratedMessageV3.Builder
                    protected GeneratedMessageV3.FieldAccessorTable internalGetFieldAccessorTable() {
                        return TouchAnalyticsProto.internal_static_systemui_Session_TouchEvent_Pointer_fieldAccessorTable.ensureFieldAccessorsInitialized(Pointer.class, Builder.class);
                    }

                    private void maybeForceBuilderInitialization() {
                        if (Pointer.alwaysUseFieldBuilders) {
                            getRemovedBoundingBoxFieldBuilder();
                        }
                    }

                    @Override // com.google.protobuf.GeneratedMessageV3.Builder, com.google.protobuf.AbstractMessage.Builder, com.google.protobuf.MessageLite.Builder, com.google.protobuf.Message.Builder
                    public Builder clear() {
                        super.clear();
                        this.x_ = 0.0f;
                        this.bitField0_ &= -2;
                        this.y_ = 0.0f;
                        this.bitField0_ &= -3;
                        this.size_ = 0.0f;
                        this.bitField0_ &= -5;
                        this.pressure_ = 0.0f;
                        this.bitField0_ &= -9;
                        this.id_ = 0;
                        this.bitField0_ &= -17;
                        this.removedLength_ = 0.0f;
                        this.bitField0_ &= -33;
                        SingleFieldBuilderV3<BoundingBox, BoundingBox.Builder, BoundingBoxOrBuilder> singleFieldBuilderV3 = this.removedBoundingBoxBuilder_;
                        if (singleFieldBuilderV3 == null) {
                            this.removedBoundingBox_ = null;
                        } else {
                            singleFieldBuilderV3.clear();
                        }
                        this.bitField0_ &= -65;
                        return this;
                    }

                    @Override // com.google.protobuf.GeneratedMessageV3.Builder, com.google.protobuf.Message.Builder, com.google.protobuf.MessageOrBuilder
                    public Descriptors.Descriptor getDescriptorForType() {
                        return TouchAnalyticsProto.internal_static_systemui_Session_TouchEvent_Pointer_descriptor;
                    }

                    @Override // com.google.protobuf.MessageLiteOrBuilder, com.google.protobuf.MessageOrBuilder
                    public Pointer getDefaultInstanceForType() {
                        return Pointer.getDefaultInstance();
                    }

                    @Override // com.google.protobuf.MessageLite.Builder, com.google.protobuf.Message.Builder
                    public Pointer build() {
                        Pointer pointerBuildPartial = buildPartial();
                        if (pointerBuildPartial.isInitialized()) {
                            return pointerBuildPartial;
                        }
                        throw newUninitializedMessageException((Message) pointerBuildPartial);
                    }

                    @Override // com.google.protobuf.MessageLite.Builder, com.google.protobuf.Message.Builder
                    public Pointer buildPartial() {
                        Pointer pointer = new Pointer(this);
                        int i = this.bitField0_;
                        int i2 = (i & 1) != 1 ? 0 : 1;
                        pointer.x = this.x_;
                        if ((i & 2) == 2) {
                            i2 |= 2;
                        }
                        pointer.y = this.y_;
                        if ((i & 4) == 4) {
                            i2 |= 4;
                        }
                        pointer.size = this.size_;
                        if ((i & 8) == 8) {
                            i2 |= 8;
                        }
                        pointer.pressure = this.pressure_;
                        if ((i & 16) == 16) {
                            i2 |= 16;
                        }
                        pointer.id = this.id_;
                        if ((i & 32) == 32) {
                            i2 |= 32;
                        }
                        pointer.removedLength = this.removedLength_;
                        if ((i & 64) == 64) {
                            i2 |= 64;
                        }
                        SingleFieldBuilderV3<BoundingBox, BoundingBox.Builder, BoundingBoxOrBuilder> singleFieldBuilderV3 = this.removedBoundingBoxBuilder_;
                        if (singleFieldBuilderV3 == null) {
                            pointer.removedBoundingBox = this.removedBoundingBox_;
                        } else {
                            pointer.removedBoundingBox = (BoundingBox) singleFieldBuilderV3.build();
                        }
                        pointer.bitField0 = i2;
                        onBuilt();
                        return pointer;
                    }

                    @Override // com.google.protobuf.GeneratedMessageV3.Builder, com.google.protobuf.AbstractMessage.Builder, com.google.protobuf.AbstractMessageLite.Builder
                    /* JADX INFO: renamed from: clone */
                    public Builder mo26clone() {
                        return (Builder) super.mo26clone();
                    }

                    @Override // com.google.protobuf.GeneratedMessageV3.Builder, com.google.protobuf.Message.Builder
                    public Builder setField(Descriptors.FieldDescriptor fieldDescriptor, Object obj) {
                        return (Builder) super.setField(fieldDescriptor, obj);
                    }

                    @Override // com.google.protobuf.GeneratedMessageV3.Builder, com.google.protobuf.Message.Builder
                    public Builder clearField(Descriptors.FieldDescriptor fieldDescriptor) {
                        return (Builder) super.clearField(fieldDescriptor);
                    }

                    @Override // com.google.protobuf.GeneratedMessageV3.Builder, com.google.protobuf.AbstractMessage.Builder, com.google.protobuf.Message.Builder
                    public Builder clearOneof(Descriptors.OneofDescriptor oneofDescriptor) {
                        return (Builder) super.clearOneof(oneofDescriptor);
                    }

                    @Override // com.google.protobuf.GeneratedMessageV3.Builder, com.google.protobuf.Message.Builder
                    public Builder setRepeatedField(Descriptors.FieldDescriptor fieldDescriptor, int i, Object obj) {
                        return (Builder) super.setRepeatedField(fieldDescriptor, i, obj);
                    }

                    @Override // com.google.protobuf.GeneratedMessageV3.Builder, com.google.protobuf.Message.Builder
                    public Builder addRepeatedField(Descriptors.FieldDescriptor fieldDescriptor, Object obj) {
                        return (Builder) super.addRepeatedField(fieldDescriptor, obj);
                    }

                    @Override // com.google.protobuf.AbstractMessage.Builder, com.google.protobuf.Message.Builder
                    public Builder mergeFrom(Message message) {
                        if (message instanceof Pointer) {
                            return mergeFrom((Pointer) message);
                        }
                        super.mergeFrom(message);
                        return this;
                    }

                    public Builder mergeFrom(Pointer pointer) {
                        if (pointer == Pointer.getDefaultInstance()) {
                            return this;
                        }
                        if (pointer.hasX()) {
                            setX(pointer.getX());
                        }
                        if (pointer.hasY()) {
                            setY(pointer.getY());
                        }
                        if (pointer.hasSize()) {
                            setSize(pointer.getSize());
                        }
                        if (pointer.hasPressure()) {
                            setPressure(pointer.getPressure());
                        }
                        if (pointer.hasId()) {
                            setId(pointer.getId());
                        }
                        if (pointer.hasRemovedLength()) {
                            setRemovedLength(pointer.getRemovedLength());
                        }
                        if (pointer.hasRemovedBoundingBox()) {
                            mergeRemovedBoundingBox(pointer.getRemovedBoundingBox());
                        }
                        mergeUnknownFields(pointer.unknownFields);
                        onChanged();
                        return this;
                    }

                    /* JADX WARN: Code duplicated, block: B:16:0x0021  */
                    @Override // com.google.protobuf.AbstractMessage.Builder, com.google.protobuf.AbstractMessageLite.Builder, com.google.protobuf.MessageLite.Builder, com.google.protobuf.Message.Builder
                    public Builder mergeFrom(CodedInputStream codedInputStream, ExtensionRegistryLite extensionRegistryLite) throws Throwable {
                        Pointer pointer = null;
                        try {
                            try {
                                Pointer partialFrom = Pointer.PARSER.parsePartialFrom(codedInputStream, extensionRegistryLite);
                                if (partialFrom != null) {
                                    mergeFrom(partialFrom);
                                }
                                return this;
                            } catch (Throwable th) {
                                th = th;
                                if (pointer != null) {
                                    mergeFrom(pointer);
                                }
                                throw th;
                            }
                        } catch (InvalidProtocolBufferException e) {
                            Pointer pointer2 = (Pointer) e.getUnfinishedMessage();
                            try {
                                throw e.unwrapIOException();
                            } catch (Throwable th2) {
                                th = th2;
                                pointer = pointer2;
                                if (pointer != null) {
                                    mergeFrom(pointer);
                                }
                                throw th;
                            }
                        }
                    }

                    @Override // com.android.systemui.statusbar.phone.nano.TouchAnalyticsProto.Session.TouchEvent.PointerOrBuilder
                    public boolean hasX() {
                        return (this.bitField0_ & 1) == 1;
                    }

                    @Override // com.android.systemui.statusbar.phone.nano.TouchAnalyticsProto.Session.TouchEvent.PointerOrBuilder
                    public float getX() {
                        return this.x_;
                    }

                    public Builder setX(float f) {
                        this.bitField0_ |= 1;
                        this.x_ = f;
                        onChanged();
                        return this;
                    }

                    public Builder clearX() {
                        this.bitField0_ &= -2;
                        this.x_ = 0.0f;
                        onChanged();
                        return this;
                    }

                    @Override // com.android.systemui.statusbar.phone.nano.TouchAnalyticsProto.Session.TouchEvent.PointerOrBuilder
                    public boolean hasY() {
                        return (this.bitField0_ & 2) == 2;
                    }

                    @Override // com.android.systemui.statusbar.phone.nano.TouchAnalyticsProto.Session.TouchEvent.PointerOrBuilder
                    public float getY() {
                        return this.y_;
                    }

                    public Builder setY(float f) {
                        this.bitField0_ |= 2;
                        this.y_ = f;
                        onChanged();
                        return this;
                    }

                    public Builder clearY() {
                        this.bitField0_ &= -3;
                        this.y_ = 0.0f;
                        onChanged();
                        return this;
                    }

                    @Override // com.android.systemui.statusbar.phone.nano.TouchAnalyticsProto.Session.TouchEvent.PointerOrBuilder
                    public boolean hasSize() {
                        return (this.bitField0_ & 4) == 4;
                    }

                    @Override // com.android.systemui.statusbar.phone.nano.TouchAnalyticsProto.Session.TouchEvent.PointerOrBuilder
                    public float getSize() {
                        return this.size_;
                    }

                    public Builder setSize(float f) {
                        this.bitField0_ |= 4;
                        this.size_ = f;
                        onChanged();
                        return this;
                    }

                    public Builder clearSize() {
                        this.bitField0_ &= -5;
                        this.size_ = 0.0f;
                        onChanged();
                        return this;
                    }

                    @Override // com.android.systemui.statusbar.phone.nano.TouchAnalyticsProto.Session.TouchEvent.PointerOrBuilder
                    public boolean hasPressure() {
                        return (this.bitField0_ & 8) == 8;
                    }

                    @Override // com.android.systemui.statusbar.phone.nano.TouchAnalyticsProto.Session.TouchEvent.PointerOrBuilder
                    public float getPressure() {
                        return this.pressure_;
                    }

                    public Builder setPressure(float f) {
                        this.bitField0_ |= 8;
                        this.pressure_ = f;
                        onChanged();
                        return this;
                    }

                    public Builder clearPressure() {
                        this.bitField0_ &= -9;
                        this.pressure_ = 0.0f;
                        onChanged();
                        return this;
                    }

                    @Override // com.android.systemui.statusbar.phone.nano.TouchAnalyticsProto.Session.TouchEvent.PointerOrBuilder
                    public boolean hasId() {
                        return (this.bitField0_ & 16) == 16;
                    }

                    @Override // com.android.systemui.statusbar.phone.nano.TouchAnalyticsProto.Session.TouchEvent.PointerOrBuilder
                    public int getId() {
                        return this.id_;
                    }

                    public Builder setId(int i) {
                        this.bitField0_ |= 16;
                        this.id_ = i;
                        onChanged();
                        return this;
                    }

                    public Builder clearId() {
                        this.bitField0_ &= -17;
                        this.id_ = 0;
                        onChanged();
                        return this;
                    }

                    @Override // com.android.systemui.statusbar.phone.nano.TouchAnalyticsProto.Session.TouchEvent.PointerOrBuilder
                    public boolean hasRemovedLength() {
                        return (this.bitField0_ & 32) == 32;
                    }

                    @Override // com.android.systemui.statusbar.phone.nano.TouchAnalyticsProto.Session.TouchEvent.PointerOrBuilder
                    public float getRemovedLength() {
                        return this.removedLength_;
                    }

                    public Builder setRemovedLength(float f) {
                        this.bitField0_ |= 32;
                        this.removedLength_ = f;
                        onChanged();
                        return this;
                    }

                    public Builder clearRemovedLength() {
                        this.bitField0_ &= -33;
                        this.removedLength_ = 0.0f;
                        onChanged();
                        return this;
                    }

                    @Override // com.android.systemui.statusbar.phone.nano.TouchAnalyticsProto.Session.TouchEvent.PointerOrBuilder
                    public boolean hasRemovedBoundingBox() {
                        return (this.bitField0_ & 64) == 64;
                    }

                    @Override // com.android.systemui.statusbar.phone.nano.TouchAnalyticsProto.Session.TouchEvent.PointerOrBuilder
                    public BoundingBox getRemovedBoundingBox() {
                        SingleFieldBuilderV3<BoundingBox, BoundingBox.Builder, BoundingBoxOrBuilder> singleFieldBuilderV3 = this.removedBoundingBoxBuilder_;
                        if (singleFieldBuilderV3 == null) {
                            BoundingBox boundingBox = this.removedBoundingBox_;
                            return boundingBox == null ? BoundingBox.getDefaultInstance() : boundingBox;
                        }
                        return (BoundingBox) singleFieldBuilderV3.getMessage();
                    }

                    public Builder setRemovedBoundingBox(BoundingBox boundingBox) {
                        SingleFieldBuilderV3<BoundingBox, BoundingBox.Builder, BoundingBoxOrBuilder> singleFieldBuilderV3 = this.removedBoundingBoxBuilder_;
                        if (singleFieldBuilderV3 != null) {
                            singleFieldBuilderV3.setMessage(boundingBox);
                        } else {
                            if (boundingBox == null) {
                                throw new NullPointerException();
                            }
                            this.removedBoundingBox_ = boundingBox;
                            onChanged();
                        }
                        this.bitField0_ |= 64;
                        return this;
                    }

                    public Builder setRemovedBoundingBox(BoundingBox.Builder builder) {
                        SingleFieldBuilderV3<BoundingBox, BoundingBox.Builder, BoundingBoxOrBuilder> singleFieldBuilderV3 = this.removedBoundingBoxBuilder_;
                        if (singleFieldBuilderV3 == null) {
                            this.removedBoundingBox_ = builder.build();
                            onChanged();
                        } else {
                            singleFieldBuilderV3.setMessage(builder.build());
                        }
                        this.bitField0_ |= 64;
                        return this;
                    }

                    public Builder mergeRemovedBoundingBox(BoundingBox boundingBox) {
                        BoundingBox boundingBox2;
                        SingleFieldBuilderV3<BoundingBox, BoundingBox.Builder, BoundingBoxOrBuilder> singleFieldBuilderV3 = this.removedBoundingBoxBuilder_;
                        if (singleFieldBuilderV3 == null) {
                            if ((this.bitField0_ & 64) == 64 && (boundingBox2 = this.removedBoundingBox_) != null && boundingBox2 != BoundingBox.getDefaultInstance()) {
                                this.removedBoundingBox_ = BoundingBox.newBuilder(this.removedBoundingBox_).mergeFrom(boundingBox).buildPartial();
                            } else {
                                this.removedBoundingBox_ = boundingBox;
                            }
                            onChanged();
                        } else {
                            singleFieldBuilderV3.mergeFrom(boundingBox);
                        }
                        this.bitField0_ |= 64;
                        return this;
                    }

                    public Builder clearRemovedBoundingBox() {
                        SingleFieldBuilderV3<BoundingBox, BoundingBox.Builder, BoundingBoxOrBuilder> singleFieldBuilderV3 = this.removedBoundingBoxBuilder_;
                        if (singleFieldBuilderV3 == null) {
                            this.removedBoundingBox_ = null;
                            onChanged();
                        } else {
                            singleFieldBuilderV3.clear();
                        }
                        this.bitField0_ &= -65;
                        return this;
                    }

                    public BoundingBox.Builder getRemovedBoundingBoxBuilder() {
                        this.bitField0_ |= 64;
                        onChanged();
                        return (BoundingBox.Builder) getRemovedBoundingBoxFieldBuilder().getBuilder();
                    }

                    @Override // com.android.systemui.statusbar.phone.nano.TouchAnalyticsProto.Session.TouchEvent.PointerOrBuilder
                    public BoundingBoxOrBuilder getRemovedBoundingBoxOrBuilder() {
                        SingleFieldBuilderV3<BoundingBox, BoundingBox.Builder, BoundingBoxOrBuilder> singleFieldBuilderV3 = this.removedBoundingBoxBuilder_;
                        if (singleFieldBuilderV3 != null) {
                            return (BoundingBoxOrBuilder) singleFieldBuilderV3.getMessageOrBuilder();
                        }
                        BoundingBox boundingBox = this.removedBoundingBox_;
                        return boundingBox == null ? BoundingBox.getDefaultInstance() : boundingBox;
                    }

                    private SingleFieldBuilderV3<BoundingBox, BoundingBox.Builder, BoundingBoxOrBuilder> getRemovedBoundingBoxFieldBuilder() {
                        if (this.removedBoundingBoxBuilder_ == null) {
                            this.removedBoundingBoxBuilder_ = new SingleFieldBuilderV3<>(getRemovedBoundingBox(), getParentForChildren(), isClean());
                            this.removedBoundingBox_ = null;
                        }
                        return this.removedBoundingBoxBuilder_;
                    }

                    @Override // com.google.protobuf.GeneratedMessageV3.Builder, com.google.protobuf.Message.Builder
                    public final Builder setUnknownFields(UnknownFieldSet unknownFieldSet) {
                        return (Builder) super.setUnknownFields(unknownFieldSet);
                    }

                    @Override // com.google.protobuf.GeneratedMessageV3.Builder, com.google.protobuf.AbstractMessage.Builder, com.google.protobuf.Message.Builder
                    public final Builder mergeUnknownFields(UnknownFieldSet unknownFieldSet) {
                        return (Builder) super.mergeUnknownFields(unknownFieldSet);
                    }
                }
            }

            public static final class Builder extends GeneratedMessageV3.Builder<Builder> implements TouchEventOrBuilder {
                private int actionIndex_;
                private int action_;
                private int bitField0_;
                private RepeatedFieldBuilderV3<Pointer, Pointer.Builder, PointerOrBuilder> pointersBuilder_;
                private List<Pointer> pointers_;
                private SingleFieldBuilderV3<BoundingBox, BoundingBox.Builder, BoundingBoxOrBuilder> removedBoundingBoxBuilder_;
                private BoundingBox removedBoundingBox_;
                private boolean removedRedacted_;
                private long timeOffsetNanos_;

                @Override // com.google.protobuf.GeneratedMessageV3.Builder, com.google.protobuf.MessageLiteOrBuilder
                public final boolean isInitialized() {
                    return true;
                }

                private Builder() {
                    this.action_ = 0;
                    this.pointers_ = Collections.emptyList();
                    this.removedBoundingBox_ = null;
                    maybeForceBuilderInitialization();
                }

                private Builder(GeneratedMessageV3.BuilderParent builderParent) {
                    super(builderParent);
                    this.action_ = 0;
                    this.pointers_ = Collections.emptyList();
                    this.removedBoundingBox_ = null;
                    maybeForceBuilderInitialization();
                }

                public static final Descriptors.Descriptor getDescriptor() {
                    return TouchAnalyticsProto.internal_static_systemui_Session_TouchEvent_descriptor;
                }

                @Override // com.google.protobuf.GeneratedMessageV3.Builder
                protected GeneratedMessageV3.FieldAccessorTable internalGetFieldAccessorTable() {
                    return TouchAnalyticsProto.internal_static_systemui_Session_TouchEvent_fieldAccessorTable.ensureFieldAccessorsInitialized(TouchEvent.class, Builder.class);
                }

                private void maybeForceBuilderInitialization() {
                    if (TouchEvent.alwaysUseFieldBuilders) {
                        getPointersFieldBuilder();
                        getRemovedBoundingBoxFieldBuilder();
                    }
                }

                @Override // com.google.protobuf.GeneratedMessageV3.Builder, com.google.protobuf.AbstractMessage.Builder, com.google.protobuf.MessageLite.Builder, com.google.protobuf.Message.Builder
                public Builder clear() {
                    super.clear();
                    this.timeOffsetNanos_ = 0L;
                    this.bitField0_ &= -2;
                    this.action_ = 0;
                    this.bitField0_ &= -3;
                    this.actionIndex_ = 0;
                    this.bitField0_ &= -5;
                    RepeatedFieldBuilderV3<Pointer, Pointer.Builder, PointerOrBuilder> repeatedFieldBuilderV3 = this.pointersBuilder_;
                    if (repeatedFieldBuilderV3 == null) {
                        this.pointers_ = Collections.emptyList();
                        this.bitField0_ &= -9;
                    } else {
                        repeatedFieldBuilderV3.clear();
                    }
                    this.removedRedacted_ = false;
                    this.bitField0_ &= -17;
                    SingleFieldBuilderV3<BoundingBox, BoundingBox.Builder, BoundingBoxOrBuilder> singleFieldBuilderV3 = this.removedBoundingBoxBuilder_;
                    if (singleFieldBuilderV3 == null) {
                        this.removedBoundingBox_ = null;
                    } else {
                        singleFieldBuilderV3.clear();
                    }
                    this.bitField0_ &= -33;
                    return this;
                }

                @Override // com.google.protobuf.GeneratedMessageV3.Builder, com.google.protobuf.Message.Builder, com.google.protobuf.MessageOrBuilder
                public Descriptors.Descriptor getDescriptorForType() {
                    return TouchAnalyticsProto.internal_static_systemui_Session_TouchEvent_descriptor;
                }

                @Override // com.google.protobuf.MessageLiteOrBuilder, com.google.protobuf.MessageOrBuilder
                public TouchEvent getDefaultInstanceForType() {
                    return TouchEvent.getDefaultInstance();
                }

                @Override // com.google.protobuf.MessageLite.Builder, com.google.protobuf.Message.Builder
                public TouchEvent build() {
                    TouchEvent touchEventBuildPartial = buildPartial();
                    if (touchEventBuildPartial.isInitialized()) {
                        return touchEventBuildPartial;
                    }
                    throw newUninitializedMessageException((Message) touchEventBuildPartial);
                }

                @Override // com.google.protobuf.MessageLite.Builder, com.google.protobuf.Message.Builder
                public TouchEvent buildPartial() {
                    TouchEvent touchEvent = new TouchEvent(this);
                    int i = this.bitField0_;
                    int i2 = (i & 1) != 1 ? 0 : 1;
                    touchEvent.timeOffsetNanos = this.timeOffsetNanos_;
                    if ((i & 2) == 2) {
                        i2 |= 2;
                    }
                    touchEvent.action = this.action_;
                    if ((i & 4) == 4) {
                        i2 |= 4;
                    }
                    touchEvent.actionIndex = this.actionIndex_;
                    RepeatedFieldBuilderV3<Pointer, Pointer.Builder, PointerOrBuilder> repeatedFieldBuilderV3 = this.pointersBuilder_;
                    if (repeatedFieldBuilderV3 == null) {
                        if ((this.bitField0_ & 8) == 8) {
                            this.pointers_ = Collections.unmodifiableList(this.pointers_);
                            this.bitField0_ &= -9;
                        }
                        touchEvent.pointers = this.pointers_;
                    } else {
                        touchEvent.pointers = repeatedFieldBuilderV3.build();
                    }
                    if ((i & 16) == 16) {
                        i2 |= 8;
                    }
                    touchEvent.removedRedacted = this.removedRedacted_;
                    if ((i & 32) == 32) {
                        i2 |= 16;
                    }
                    SingleFieldBuilderV3<BoundingBox, BoundingBox.Builder, BoundingBoxOrBuilder> singleFieldBuilderV3 = this.removedBoundingBoxBuilder_;
                    if (singleFieldBuilderV3 == null) {
                        touchEvent.removedBoundingBox = this.removedBoundingBox_;
                    } else {
                        touchEvent.removedBoundingBox = (BoundingBox) singleFieldBuilderV3.build();
                    }
                    touchEvent.bitField0 = i2;
                    onBuilt();
                    return touchEvent;
                }

                @Override // com.google.protobuf.GeneratedMessageV3.Builder, com.google.protobuf.AbstractMessage.Builder, com.google.protobuf.AbstractMessageLite.Builder
                /* JADX INFO: renamed from: clone */
                public Builder mo26clone() {
                    return (Builder) super.mo26clone();
                }

                @Override // com.google.protobuf.GeneratedMessageV3.Builder, com.google.protobuf.Message.Builder
                public Builder setField(Descriptors.FieldDescriptor fieldDescriptor, Object obj) {
                    return (Builder) super.setField(fieldDescriptor, obj);
                }

                @Override // com.google.protobuf.GeneratedMessageV3.Builder, com.google.protobuf.Message.Builder
                public Builder clearField(Descriptors.FieldDescriptor fieldDescriptor) {
                    return (Builder) super.clearField(fieldDescriptor);
                }

                @Override // com.google.protobuf.GeneratedMessageV3.Builder, com.google.protobuf.AbstractMessage.Builder, com.google.protobuf.Message.Builder
                public Builder clearOneof(Descriptors.OneofDescriptor oneofDescriptor) {
                    return (Builder) super.clearOneof(oneofDescriptor);
                }

                @Override // com.google.protobuf.GeneratedMessageV3.Builder, com.google.protobuf.Message.Builder
                public Builder setRepeatedField(Descriptors.FieldDescriptor fieldDescriptor, int i, Object obj) {
                    return (Builder) super.setRepeatedField(fieldDescriptor, i, obj);
                }

                @Override // com.google.protobuf.GeneratedMessageV3.Builder, com.google.protobuf.Message.Builder
                public Builder addRepeatedField(Descriptors.FieldDescriptor fieldDescriptor, Object obj) {
                    return (Builder) super.addRepeatedField(fieldDescriptor, obj);
                }

                @Override // com.google.protobuf.AbstractMessage.Builder, com.google.protobuf.Message.Builder
                public Builder mergeFrom(Message message) {
                    if (message instanceof TouchEvent) {
                        return mergeFrom((TouchEvent) message);
                    }
                    super.mergeFrom(message);
                    return this;
                }

                public Builder mergeFrom(TouchEvent touchEvent) {
                    if (touchEvent == TouchEvent.getDefaultInstance()) {
                        return this;
                    }
                    if (touchEvent.hasTimeOffsetNanos()) {
                        setTimeOffsetNanos(touchEvent.getTimeOffsetNanos());
                    }
                    if (touchEvent.hasAction()) {
                        setAction(touchEvent.getAction());
                    }
                    if (touchEvent.hasActionIndex()) {
                        setActionIndex(touchEvent.getActionIndex());
                    }
                    if (this.pointersBuilder_ == null) {
                        if (!touchEvent.pointers.isEmpty()) {
                            if (this.pointers_.isEmpty()) {
                                this.pointers_ = touchEvent.pointers;
                                this.bitField0_ &= -9;
                            } else {
                                ensurePointersIsMutable();
                                this.pointers_.addAll(touchEvent.pointers);
                            }
                            onChanged();
                        }
                    } else if (!touchEvent.pointers.isEmpty()) {
                        if (this.pointersBuilder_.isEmpty()) {
                            this.pointersBuilder_.dispose();
                            this.pointersBuilder_ = null;
                            this.pointers_ = touchEvent.pointers;
                            this.bitField0_ &= -9;
                            this.pointersBuilder_ = TouchEvent.alwaysUseFieldBuilders ? getPointersFieldBuilder() : null;
                        } else {
                            this.pointersBuilder_.addAllMessages(touchEvent.pointers);
                        }
                    }
                    if (touchEvent.hasRemovedRedacted()) {
                        setRemovedRedacted(touchEvent.getRemovedRedacted());
                    }
                    if (touchEvent.hasRemovedBoundingBox()) {
                        mergeRemovedBoundingBox(touchEvent.getRemovedBoundingBox());
                    }
                    mergeUnknownFields(touchEvent.unknownFields);
                    onChanged();
                    return this;
                }

                /* JADX WARN: Code duplicated, block: B:16:0x0021  */
                @Override // com.google.protobuf.AbstractMessage.Builder, com.google.protobuf.AbstractMessageLite.Builder, com.google.protobuf.MessageLite.Builder, com.google.protobuf.Message.Builder
                public Builder mergeFrom(CodedInputStream codedInputStream, ExtensionRegistryLite extensionRegistryLite) throws Throwable {
                    TouchEvent touchEvent = null;
                    try {
                        try {
                            TouchEvent partialFrom = TouchEvent.PARSER.parsePartialFrom(codedInputStream, extensionRegistryLite);
                            if (partialFrom != null) {
                                mergeFrom(partialFrom);
                            }
                            return this;
                        } catch (Throwable th) {
                            th = th;
                            if (touchEvent != null) {
                                mergeFrom(touchEvent);
                            }
                            throw th;
                        }
                    } catch (InvalidProtocolBufferException e) {
                        TouchEvent touchEvent2 = (TouchEvent) e.getUnfinishedMessage();
                        try {
                            throw e.unwrapIOException();
                        } catch (Throwable th2) {
                            th = th2;
                            touchEvent = touchEvent2;
                            if (touchEvent != null) {
                                mergeFrom(touchEvent);
                            }
                            throw th;
                        }
                    }
                }

                @Override // com.android.systemui.statusbar.phone.nano.TouchAnalyticsProto.Session.TouchEventOrBuilder
                public boolean hasTimeOffsetNanos() {
                    return (this.bitField0_ & 1) == 1;
                }

                @Override // com.android.systemui.statusbar.phone.nano.TouchAnalyticsProto.Session.TouchEventOrBuilder
                public long getTimeOffsetNanos() {
                    return this.timeOffsetNanos_;
                }

                public Builder setTimeOffsetNanos(long j) {
                    this.bitField0_ |= 1;
                    this.timeOffsetNanos_ = j;
                    onChanged();
                    return this;
                }

                public Builder clearTimeOffsetNanos() {
                    this.bitField0_ &= -2;
                    this.timeOffsetNanos_ = 0L;
                    onChanged();
                    return this;
                }

                @Override // com.android.systemui.statusbar.phone.nano.TouchAnalyticsProto.Session.TouchEventOrBuilder
                public boolean hasAction() {
                    return (this.bitField0_ & 2) == 2;
                }

                @Override // com.android.systemui.statusbar.phone.nano.TouchAnalyticsProto.Session.TouchEventOrBuilder
                public Action getAction() {
                    Action actionValueOf = Action.valueOf(this.action_);
                    return actionValueOf == null ? Action.DOWN : actionValueOf;
                }

                public Builder setAction(Action action) {
                    if (action == null) {
                        throw new NullPointerException();
                    }
                    this.bitField0_ |= 2;
                    this.action_ = action.getNumber();
                    onChanged();
                    return this;
                }

                public Builder clearAction() {
                    this.bitField0_ &= -3;
                    this.action_ = 0;
                    onChanged();
                    return this;
                }

                @Override // com.android.systemui.statusbar.phone.nano.TouchAnalyticsProto.Session.TouchEventOrBuilder
                public boolean hasActionIndex() {
                    return (this.bitField0_ & 4) == 4;
                }

                @Override // com.android.systemui.statusbar.phone.nano.TouchAnalyticsProto.Session.TouchEventOrBuilder
                public int getActionIndex() {
                    return this.actionIndex_;
                }

                public Builder setActionIndex(int i) {
                    this.bitField0_ |= 4;
                    this.actionIndex_ = i;
                    onChanged();
                    return this;
                }

                public Builder clearActionIndex() {
                    this.bitField0_ &= -5;
                    this.actionIndex_ = 0;
                    onChanged();
                    return this;
                }

                private void ensurePointersIsMutable() {
                    if ((this.bitField0_ & 8) != 8) {
                        this.pointers_ = new ArrayList(this.pointers_);
                        this.bitField0_ |= 8;
                    }
                }

                @Override // com.android.systemui.statusbar.phone.nano.TouchAnalyticsProto.Session.TouchEventOrBuilder
                public List<Pointer> getPointersList() {
                    RepeatedFieldBuilderV3<Pointer, Pointer.Builder, PointerOrBuilder> repeatedFieldBuilderV3 = this.pointersBuilder_;
                    if (repeatedFieldBuilderV3 == null) {
                        return Collections.unmodifiableList(this.pointers_);
                    }
                    return repeatedFieldBuilderV3.getMessageList();
                }

                @Override // com.android.systemui.statusbar.phone.nano.TouchAnalyticsProto.Session.TouchEventOrBuilder
                public int getPointersCount() {
                    RepeatedFieldBuilderV3<Pointer, Pointer.Builder, PointerOrBuilder> repeatedFieldBuilderV3 = this.pointersBuilder_;
                    if (repeatedFieldBuilderV3 == null) {
                        return this.pointers_.size();
                    }
                    return repeatedFieldBuilderV3.getCount();
                }

                @Override // com.android.systemui.statusbar.phone.nano.TouchAnalyticsProto.Session.TouchEventOrBuilder
                public Pointer getPointers(int i) {
                    RepeatedFieldBuilderV3<Pointer, Pointer.Builder, PointerOrBuilder> repeatedFieldBuilderV3 = this.pointersBuilder_;
                    if (repeatedFieldBuilderV3 == null) {
                        return this.pointers_.get(i);
                    }
                    return (Pointer) repeatedFieldBuilderV3.getMessage(i);
                }

                public Builder setPointers(int i, Pointer pointer) {
                    RepeatedFieldBuilderV3<Pointer, Pointer.Builder, PointerOrBuilder> repeatedFieldBuilderV3 = this.pointersBuilder_;
                    if (repeatedFieldBuilderV3 != null) {
                        repeatedFieldBuilderV3.setMessage(i, pointer);
                    } else {
                        if (pointer == null) {
                            throw new NullPointerException();
                        }
                        ensurePointersIsMutable();
                        this.pointers_.set(i, pointer);
                        onChanged();
                    }
                    return this;
                }

                public Builder setPointers(int i, Pointer.Builder builder) {
                    RepeatedFieldBuilderV3<Pointer, Pointer.Builder, PointerOrBuilder> repeatedFieldBuilderV3 = this.pointersBuilder_;
                    if (repeatedFieldBuilderV3 == null) {
                        ensurePointersIsMutable();
                        this.pointers_.set(i, builder.build());
                        onChanged();
                    } else {
                        repeatedFieldBuilderV3.setMessage(i, builder.build());
                    }
                    return this;
                }

                public Builder addPointers(Pointer pointer) {
                    RepeatedFieldBuilderV3<Pointer, Pointer.Builder, PointerOrBuilder> repeatedFieldBuilderV3 = this.pointersBuilder_;
                    if (repeatedFieldBuilderV3 != null) {
                        repeatedFieldBuilderV3.addMessage(pointer);
                    } else {
                        if (pointer == null) {
                            throw new NullPointerException();
                        }
                        ensurePointersIsMutable();
                        this.pointers_.add(pointer);
                        onChanged();
                    }
                    return this;
                }

                public Builder addPointers(int i, Pointer pointer) {
                    RepeatedFieldBuilderV3<Pointer, Pointer.Builder, PointerOrBuilder> repeatedFieldBuilderV3 = this.pointersBuilder_;
                    if (repeatedFieldBuilderV3 != null) {
                        repeatedFieldBuilderV3.addMessage(i, pointer);
                    } else {
                        if (pointer == null) {
                            throw new NullPointerException();
                        }
                        ensurePointersIsMutable();
                        this.pointers_.add(i, pointer);
                        onChanged();
                    }
                    return this;
                }

                public Builder addPointers(Pointer.Builder builder) {
                    RepeatedFieldBuilderV3<Pointer, Pointer.Builder, PointerOrBuilder> repeatedFieldBuilderV3 = this.pointersBuilder_;
                    if (repeatedFieldBuilderV3 == null) {
                        ensurePointersIsMutable();
                        this.pointers_.add(builder.build());
                        onChanged();
                    } else {
                        repeatedFieldBuilderV3.addMessage(builder.build());
                    }
                    return this;
                }

                public Builder addPointers(int i, Pointer.Builder builder) {
                    RepeatedFieldBuilderV3<Pointer, Pointer.Builder, PointerOrBuilder> repeatedFieldBuilderV3 = this.pointersBuilder_;
                    if (repeatedFieldBuilderV3 == null) {
                        ensurePointersIsMutable();
                        this.pointers_.add(i, builder.build());
                        onChanged();
                    } else {
                        repeatedFieldBuilderV3.addMessage(i, builder.build());
                    }
                    return this;
                }

                public Builder addAllPointers(Iterable<? extends Pointer> iterable) {
                    RepeatedFieldBuilderV3<Pointer, Pointer.Builder, PointerOrBuilder> repeatedFieldBuilderV3 = this.pointersBuilder_;
                    if (repeatedFieldBuilderV3 == null) {
                        ensurePointersIsMutable();
                        AbstractMessageLite.Builder.addAll((Iterable) iterable, (List) this.pointers_);
                        onChanged();
                    } else {
                        repeatedFieldBuilderV3.addAllMessages(iterable);
                    }
                    return this;
                }

                public Builder clearPointers() {
                    RepeatedFieldBuilderV3<Pointer, Pointer.Builder, PointerOrBuilder> repeatedFieldBuilderV3 = this.pointersBuilder_;
                    if (repeatedFieldBuilderV3 == null) {
                        this.pointers_ = Collections.emptyList();
                        this.bitField0_ &= -9;
                        onChanged();
                    } else {
                        repeatedFieldBuilderV3.clear();
                    }
                    return this;
                }

                public Builder removePointers(int i) {
                    RepeatedFieldBuilderV3<Pointer, Pointer.Builder, PointerOrBuilder> repeatedFieldBuilderV3 = this.pointersBuilder_;
                    if (repeatedFieldBuilderV3 == null) {
                        ensurePointersIsMutable();
                        this.pointers_.remove(i);
                        onChanged();
                    } else {
                        repeatedFieldBuilderV3.remove(i);
                    }
                    return this;
                }

                public Pointer.Builder getPointersBuilder(int i) {
                    return (Pointer.Builder) getPointersFieldBuilder().getBuilder(i);
                }

                @Override // com.android.systemui.statusbar.phone.nano.TouchAnalyticsProto.Session.TouchEventOrBuilder
                public PointerOrBuilder getPointersOrBuilder(int i) {
                    RepeatedFieldBuilderV3<Pointer, Pointer.Builder, PointerOrBuilder> repeatedFieldBuilderV3 = this.pointersBuilder_;
                    if (repeatedFieldBuilderV3 == null) {
                        return this.pointers_.get(i);
                    }
                    return (PointerOrBuilder) repeatedFieldBuilderV3.getMessageOrBuilder(i);
                }

                @Override // com.android.systemui.statusbar.phone.nano.TouchAnalyticsProto.Session.TouchEventOrBuilder
                public List<? extends PointerOrBuilder> getPointersOrBuilderList() {
                    RepeatedFieldBuilderV3<Pointer, Pointer.Builder, PointerOrBuilder> repeatedFieldBuilderV3 = this.pointersBuilder_;
                    if (repeatedFieldBuilderV3 != null) {
                        return repeatedFieldBuilderV3.getMessageOrBuilderList();
                    }
                    return Collections.unmodifiableList(this.pointers_);
                }

                public Pointer.Builder addPointersBuilder() {
                    return (Pointer.Builder) getPointersFieldBuilder().addBuilder(Pointer.getDefaultInstance());
                }

                public Pointer.Builder addPointersBuilder(int i) {
                    return (Pointer.Builder) getPointersFieldBuilder().addBuilder(i, Pointer.getDefaultInstance());
                }

                public List<Pointer.Builder> getPointersBuilderList() {
                    return getPointersFieldBuilder().getBuilderList();
                }

                private RepeatedFieldBuilderV3<Pointer, Pointer.Builder, PointerOrBuilder> getPointersFieldBuilder() {
                    if (this.pointersBuilder_ == null) {
                        this.pointersBuilder_ = new RepeatedFieldBuilderV3<>(this.pointers_, (this.bitField0_ & 8) == 8, getParentForChildren(), isClean());
                        this.pointers_ = null;
                    }
                    return this.pointersBuilder_;
                }

                @Override // com.android.systemui.statusbar.phone.nano.TouchAnalyticsProto.Session.TouchEventOrBuilder
                public boolean hasRemovedRedacted() {
                    return (this.bitField0_ & 16) == 16;
                }

                @Override // com.android.systemui.statusbar.phone.nano.TouchAnalyticsProto.Session.TouchEventOrBuilder
                public boolean getRemovedRedacted() {
                    return this.removedRedacted_;
                }

                public Builder setRemovedRedacted(boolean z) {
                    this.bitField0_ |= 16;
                    this.removedRedacted_ = z;
                    onChanged();
                    return this;
                }

                public Builder clearRemovedRedacted() {
                    this.bitField0_ &= -17;
                    this.removedRedacted_ = false;
                    onChanged();
                    return this;
                }

                @Override // com.android.systemui.statusbar.phone.nano.TouchAnalyticsProto.Session.TouchEventOrBuilder
                public boolean hasRemovedBoundingBox() {
                    return (this.bitField0_ & 32) == 32;
                }

                @Override // com.android.systemui.statusbar.phone.nano.TouchAnalyticsProto.Session.TouchEventOrBuilder
                public BoundingBox getRemovedBoundingBox() {
                    SingleFieldBuilderV3<BoundingBox, BoundingBox.Builder, BoundingBoxOrBuilder> singleFieldBuilderV3 = this.removedBoundingBoxBuilder_;
                    if (singleFieldBuilderV3 == null) {
                        BoundingBox boundingBox = this.removedBoundingBox_;
                        return boundingBox == null ? BoundingBox.getDefaultInstance() : boundingBox;
                    }
                    return (BoundingBox) singleFieldBuilderV3.getMessage();
                }

                public Builder setRemovedBoundingBox(BoundingBox boundingBox) {
                    SingleFieldBuilderV3<BoundingBox, BoundingBox.Builder, BoundingBoxOrBuilder> singleFieldBuilderV3 = this.removedBoundingBoxBuilder_;
                    if (singleFieldBuilderV3 != null) {
                        singleFieldBuilderV3.setMessage(boundingBox);
                    } else {
                        if (boundingBox == null) {
                            throw new NullPointerException();
                        }
                        this.removedBoundingBox_ = boundingBox;
                        onChanged();
                    }
                    this.bitField0_ |= 32;
                    return this;
                }

                public Builder setRemovedBoundingBox(BoundingBox.Builder builder) {
                    SingleFieldBuilderV3<BoundingBox, BoundingBox.Builder, BoundingBoxOrBuilder> singleFieldBuilderV3 = this.removedBoundingBoxBuilder_;
                    if (singleFieldBuilderV3 == null) {
                        this.removedBoundingBox_ = builder.build();
                        onChanged();
                    } else {
                        singleFieldBuilderV3.setMessage(builder.build());
                    }
                    this.bitField0_ |= 32;
                    return this;
                }

                public Builder mergeRemovedBoundingBox(BoundingBox boundingBox) {
                    BoundingBox boundingBox2;
                    SingleFieldBuilderV3<BoundingBox, BoundingBox.Builder, BoundingBoxOrBuilder> singleFieldBuilderV3 = this.removedBoundingBoxBuilder_;
                    if (singleFieldBuilderV3 == null) {
                        if ((this.bitField0_ & 32) == 32 && (boundingBox2 = this.removedBoundingBox_) != null && boundingBox2 != BoundingBox.getDefaultInstance()) {
                            this.removedBoundingBox_ = BoundingBox.newBuilder(this.removedBoundingBox_).mergeFrom(boundingBox).buildPartial();
                        } else {
                            this.removedBoundingBox_ = boundingBox;
                        }
                        onChanged();
                    } else {
                        singleFieldBuilderV3.mergeFrom(boundingBox);
                    }
                    this.bitField0_ |= 32;
                    return this;
                }

                public Builder clearRemovedBoundingBox() {
                    SingleFieldBuilderV3<BoundingBox, BoundingBox.Builder, BoundingBoxOrBuilder> singleFieldBuilderV3 = this.removedBoundingBoxBuilder_;
                    if (singleFieldBuilderV3 == null) {
                        this.removedBoundingBox_ = null;
                        onChanged();
                    } else {
                        singleFieldBuilderV3.clear();
                    }
                    this.bitField0_ &= -33;
                    return this;
                }

                public BoundingBox.Builder getRemovedBoundingBoxBuilder() {
                    this.bitField0_ |= 32;
                    onChanged();
                    return (BoundingBox.Builder) getRemovedBoundingBoxFieldBuilder().getBuilder();
                }

                @Override // com.android.systemui.statusbar.phone.nano.TouchAnalyticsProto.Session.TouchEventOrBuilder
                public BoundingBoxOrBuilder getRemovedBoundingBoxOrBuilder() {
                    SingleFieldBuilderV3<BoundingBox, BoundingBox.Builder, BoundingBoxOrBuilder> singleFieldBuilderV3 = this.removedBoundingBoxBuilder_;
                    if (singleFieldBuilderV3 != null) {
                        return (BoundingBoxOrBuilder) singleFieldBuilderV3.getMessageOrBuilder();
                    }
                    BoundingBox boundingBox = this.removedBoundingBox_;
                    return boundingBox == null ? BoundingBox.getDefaultInstance() : boundingBox;
                }

                private SingleFieldBuilderV3<BoundingBox, BoundingBox.Builder, BoundingBoxOrBuilder> getRemovedBoundingBoxFieldBuilder() {
                    if (this.removedBoundingBoxBuilder_ == null) {
                        this.removedBoundingBoxBuilder_ = new SingleFieldBuilderV3<>(getRemovedBoundingBox(), getParentForChildren(), isClean());
                        this.removedBoundingBox_ = null;
                    }
                    return this.removedBoundingBoxBuilder_;
                }

                @Override // com.google.protobuf.GeneratedMessageV3.Builder, com.google.protobuf.Message.Builder
                public final Builder setUnknownFields(UnknownFieldSet unknownFieldSet) {
                    return (Builder) super.setUnknownFields(unknownFieldSet);
                }

                @Override // com.google.protobuf.GeneratedMessageV3.Builder, com.google.protobuf.AbstractMessage.Builder, com.google.protobuf.Message.Builder
                public final Builder mergeUnknownFields(UnknownFieldSet unknownFieldSet) {
                    return (Builder) super.mergeUnknownFields(unknownFieldSet);
                }
            }
        }

        public static final class SensorEvent extends GeneratedMessageV3 implements SensorEventOrBuilder {
            public static final int TIMEOFFSETNANOS_FIELD_NUMBER = 2;
            public static final int TIMESTAMP_FIELD_NUMBER = 4;
            public static final int TYPE_FIELD_NUMBER = 1;
            public static final int ZVALUES_FIELD_NUMBER = 3;
            private static final long serialVersionUID = 0;
            public int bitField0;
            public byte memoizedIsInitialized;
            public long timeOffsetNanos;
            public long timestamp;
            public int type;
            public List<Float> zvalues;

            @Deprecated
            public static final Parser<SensorEvent> PARSER = new AbstractParser<SensorEvent>() { // from class: com.android.systemui.statusbar.phone.nano.TouchAnalyticsProto.Session.SensorEvent.1
                @Override // com.google.protobuf.Parser
                public SensorEvent parsePartialFrom(CodedInputStream codedInputStream, ExtensionRegistryLite extensionRegistryLite) throws InvalidProtocolBufferException {
                    return new SensorEvent(codedInputStream, extensionRegistryLite);
                }
            };
            private static final SensorEvent DEFAULT_INSTANCE = new SensorEvent();

            private SensorEvent(GeneratedMessageV3.Builder<?> builder) {
                super(builder);
                this.memoizedIsInitialized = (byte) -1;
            }

            public SensorEvent() {
                this.memoizedIsInitialized = (byte) -1;
                this.type = 1;
                this.timeOffsetNanos = 0L;
                this.zvalues = Collections.emptyList();
                this.timestamp = 0L;
            }

            private SensorEvent(CodedInputStream codedInputStream, ExtensionRegistryLite extensionRegistryLite) throws InvalidProtocolBufferException {
                this();
                if (extensionRegistryLite == null) {
                    throw new NullPointerException();
                }
                UnknownFieldSet.Builder builderNewBuilder = UnknownFieldSet.newBuilder();
                boolean z = false;
                int i = 0;
                while (!z) {
                    try {
                        try {
                            try {
                                int tag = codedInputStream.readTag();
                                if (tag != 0) {
                                    if (tag == 8) {
                                        int i2 = codedInputStream.readEnum();
                                        if (Type.valueOf(i2) == null) {
                                            builderNewBuilder.mergeVarintField(1, i2);
                                        } else {
                                            this.bitField0 = 1 | this.bitField0;
                                            this.type = i2;
                                        }
                                    } else if (tag == 16) {
                                        this.bitField0 |= 2;
                                        this.timeOffsetNanos = codedInputStream.readUInt64();
                                    } else if (tag == 26) {
                                        int iPushLimit = codedInputStream.pushLimit(codedInputStream.readRawVarint32());
                                        if ((i & 4) != 4 && codedInputStream.getBytesUntilLimit() > 0) {
                                            this.zvalues = new ArrayList();
                                            i |= 4;
                                        }
                                        while (codedInputStream.getBytesUntilLimit() > 0) {
                                            this.zvalues.add(Float.valueOf(codedInputStream.readFloat()));
                                        }
                                        codedInputStream.popLimit(iPushLimit);
                                    } else if (tag == 29) {
                                        if ((i & 4) != 4) {
                                            this.zvalues = new ArrayList();
                                            i |= 4;
                                        }
                                        this.zvalues.add(Float.valueOf(codedInputStream.readFloat()));
                                    } else if (tag == 32) {
                                        this.bitField0 |= 4;
                                        this.timestamp = codedInputStream.readUInt64();
                                    } else if (!parseUnknownField(codedInputStream, builderNewBuilder, extensionRegistryLite, tag)) {
                                    }
                                }
                                z = true;
                            } catch (IOException e) {
                                throw new InvalidProtocolBufferException(e).setUnfinishedMessage(this);
                            }
                        } catch (InvalidProtocolBufferException e2) {
                            throw e2.setUnfinishedMessage(this);
                        }
                    } catch (Throwable th) {
                        if ((i & 4) == 4) {
                            this.zvalues = Collections.unmodifiableList(this.zvalues);
                        }
                        this.unknownFields = builderNewBuilder.build();
                        makeExtensionsImmutable();
                        throw th;
                    }
                }
                if ((i & 4) == 4) {
                    this.zvalues = Collections.unmodifiableList(this.zvalues);
                }
                this.unknownFields = builderNewBuilder.build();
                makeExtensionsImmutable();
            }

            public static final Descriptors.Descriptor getDescriptor() {
                return TouchAnalyticsProto.internal_static_systemui_Session_SensorEvent_descriptor;
            }

            public static SensorEvent parseFrom(ByteBuffer byteBuffer) throws InvalidProtocolBufferException {
                return PARSER.parseFrom(byteBuffer);
            }

            public static SensorEvent parseFrom(ByteBuffer byteBuffer, ExtensionRegistryLite extensionRegistryLite) throws InvalidProtocolBufferException {
                return PARSER.parseFrom(byteBuffer, extensionRegistryLite);
            }

            public static SensorEvent parseFrom(ByteString byteString) throws InvalidProtocolBufferException {
                return PARSER.parseFrom(byteString);
            }

            public static SensorEvent parseFrom(ByteString byteString, ExtensionRegistryLite extensionRegistryLite) throws InvalidProtocolBufferException {
                return PARSER.parseFrom(byteString, extensionRegistryLite);
            }

            public static SensorEvent parseFrom(byte[] bArr) throws InvalidProtocolBufferException {
                return PARSER.parseFrom(bArr);
            }

            public static SensorEvent parseFrom(byte[] bArr, ExtensionRegistryLite extensionRegistryLite) throws InvalidProtocolBufferException {
                return PARSER.parseFrom(bArr, extensionRegistryLite);
            }

            public static SensorEvent parseFrom(InputStream inputStream) throws IOException {
                return (SensorEvent) GeneratedMessageV3.parseWithIOException(PARSER, inputStream);
            }

            public static SensorEvent parseFrom(InputStream inputStream, ExtensionRegistryLite extensionRegistryLite) throws IOException {
                return (SensorEvent) GeneratedMessageV3.parseWithIOException(PARSER, inputStream, extensionRegistryLite);
            }

            public static SensorEvent parseDelimitedFrom(InputStream inputStream) throws IOException {
                return (SensorEvent) GeneratedMessageV3.parseDelimitedWithIOException(PARSER, inputStream);
            }

            public static SensorEvent parseDelimitedFrom(InputStream inputStream, ExtensionRegistryLite extensionRegistryLite) throws IOException {
                return (SensorEvent) GeneratedMessageV3.parseDelimitedWithIOException(PARSER, inputStream, extensionRegistryLite);
            }

            public static SensorEvent parseFrom(CodedInputStream codedInputStream) throws IOException {
                return (SensorEvent) GeneratedMessageV3.parseWithIOException(PARSER, codedInputStream);
            }

            public static SensorEvent parseFrom(CodedInputStream codedInputStream, ExtensionRegistryLite extensionRegistryLite) throws IOException {
                return (SensorEvent) GeneratedMessageV3.parseWithIOException(PARSER, codedInputStream, extensionRegistryLite);
            }

            public static Builder newBuilder() {
                return DEFAULT_INSTANCE.toBuilder();
            }

            public static Builder newBuilder(SensorEvent sensorEvent) {
                return DEFAULT_INSTANCE.toBuilder().mergeFrom(sensorEvent);
            }

            public static SensorEvent getDefaultInstance() {
                return DEFAULT_INSTANCE;
            }

            public static Parser<SensorEvent> parser() {
                return PARSER;
            }

            @Override // com.google.protobuf.GeneratedMessageV3, com.google.protobuf.MessageOrBuilder
            public final UnknownFieldSet getUnknownFields() {
                return this.unknownFields;
            }

            @Override // com.google.protobuf.GeneratedMessageV3
            protected GeneratedMessageV3.FieldAccessorTable internalGetFieldAccessorTable() {
                return TouchAnalyticsProto.internal_static_systemui_Session_SensorEvent_fieldAccessorTable.ensureFieldAccessorsInitialized(SensorEvent.class, Builder.class);
            }

            @Override // com.android.systemui.statusbar.phone.nano.TouchAnalyticsProto.Session.SensorEventOrBuilder
            public boolean hasType() {
                return (this.bitField0 & 1) == 1;
            }

            @Override // com.android.systemui.statusbar.phone.nano.TouchAnalyticsProto.Session.SensorEventOrBuilder
            public Type getType() {
                Type typeValueOf = Type.valueOf(this.type);
                return typeValueOf == null ? Type.ACCELEROMETER : typeValueOf;
            }

            @Override // com.android.systemui.statusbar.phone.nano.TouchAnalyticsProto.Session.SensorEventOrBuilder
            public boolean hasTimeOffsetNanos() {
                return (this.bitField0 & 2) == 2;
            }

            @Override // com.android.systemui.statusbar.phone.nano.TouchAnalyticsProto.Session.SensorEventOrBuilder
            public long getTimeOffsetNanos() {
                return this.timeOffsetNanos;
            }

            @Override // com.android.systemui.statusbar.phone.nano.TouchAnalyticsProto.Session.SensorEventOrBuilder
            public List<Float> getZvaluesList() {
                return this.zvalues;
            }

            @Override // com.android.systemui.statusbar.phone.nano.TouchAnalyticsProto.Session.SensorEventOrBuilder
            public int getZvaluesCount() {
                return this.zvalues.size();
            }

            @Override // com.android.systemui.statusbar.phone.nano.TouchAnalyticsProto.Session.SensorEventOrBuilder
            public float getZvalues(int i) {
                return this.zvalues.get(i).floatValue();
            }

            @Override // com.android.systemui.statusbar.phone.nano.TouchAnalyticsProto.Session.SensorEventOrBuilder
            public boolean hasTimestamp() {
                return (this.bitField0 & 4) == 4;
            }

            @Override // com.android.systemui.statusbar.phone.nano.TouchAnalyticsProto.Session.SensorEventOrBuilder
            public long getTimestamp() {
                return this.timestamp;
            }

            @Override // com.google.protobuf.GeneratedMessageV3, com.google.protobuf.AbstractMessage, com.google.protobuf.MessageLiteOrBuilder
            public final boolean isInitialized() {
                byte b = this.memoizedIsInitialized;
                if (b == 1) {
                    return true;
                }
                if (b == 0) {
                    return false;
                }
                this.memoizedIsInitialized = (byte) 1;
                return true;
            }

            @Override // com.google.protobuf.GeneratedMessageV3, com.google.protobuf.AbstractMessage, com.google.protobuf.MessageLite
            public void writeTo(CodedOutputStream codedOutputStream) throws IOException {
                if ((this.bitField0 & 1) == 1) {
                    codedOutputStream.writeEnum(1, this.type);
                }
                if ((this.bitField0 & 2) == 2) {
                    codedOutputStream.writeUInt64(2, this.timeOffsetNanos);
                }
                for (int i = 0; i < this.zvalues.size(); i++) {
                    codedOutputStream.writeFloat(3, this.zvalues.get(i).floatValue());
                }
                if ((this.bitField0 & 4) == 4) {
                    codedOutputStream.writeUInt64(4, this.timestamp);
                }
                this.unknownFields.writeTo(codedOutputStream);
            }

            @Override // com.google.protobuf.GeneratedMessageV3, com.google.protobuf.AbstractMessage, com.google.protobuf.MessageLite
            public int getSerializedSize() {
                int i = this.memoizedSize;
                if (i != -1) {
                    return i;
                }
                int iComputeEnumSize = (this.bitField0 & 1) == 1 ? 0 + CodedOutputStream.computeEnumSize(1, this.type) : 0;
                if ((this.bitField0 & 2) == 2) {
                    iComputeEnumSize += CodedOutputStream.computeUInt64Size(2, this.timeOffsetNanos);
                }
                int size = iComputeEnumSize + (getZvaluesList().size() * 4) + (getZvaluesList().size() * 1);
                if ((this.bitField0 & 4) == 4) {
                    size += CodedOutputStream.computeUInt64Size(4, this.timestamp);
                }
                int serializedSize = size + this.unknownFields.getSerializedSize();
                this.memoizedSize = serializedSize;
                return serializedSize;
            }

            @Override // com.google.protobuf.AbstractMessage, com.google.protobuf.Message
            public boolean equals(Object obj) {
                if (obj == this) {
                    return true;
                }
                if (!(obj instanceof SensorEvent)) {
                    return super.equals(obj);
                }
                SensorEvent sensorEvent = (SensorEvent) obj;
                boolean z = hasType() == sensorEvent.hasType();
                if (hasType()) {
                    z = z && this.type == sensorEvent.type;
                }
                boolean z2 = z && hasTimeOffsetNanos() == sensorEvent.hasTimeOffsetNanos();
                if (hasTimeOffsetNanos()) {
                    z2 = z2 && getTimeOffsetNanos() == sensorEvent.getTimeOffsetNanos();
                }
                boolean z3 = (z2 && getZvaluesList().equals(sensorEvent.getZvaluesList())) && hasTimestamp() == sensorEvent.hasTimestamp();
                if (hasTimestamp()) {
                    z3 = z3 && getTimestamp() == sensorEvent.getTimestamp();
                }
                return z3 && this.unknownFields.equals(sensorEvent.unknownFields);
            }

            @Override // com.google.protobuf.AbstractMessage, com.google.protobuf.Message
            public int hashCode() {
                if (this.memoizedHashCode != 0) {
                    return this.memoizedHashCode;
                }
                int iHashCode = 779 + getDescriptor().hashCode();
                if (hasType()) {
                    iHashCode = (((iHashCode * 37) + 1) * 53) + this.type;
                }
                if (hasTimeOffsetNanos()) {
                    iHashCode = (((iHashCode * 37) + 2) * 53) + Internal.hashLong(getTimeOffsetNanos());
                }
                if (getZvaluesCount() > 0) {
                    iHashCode = (((iHashCode * 37) + 3) * 53) + getZvaluesList().hashCode();
                }
                if (hasTimestamp()) {
                    iHashCode = (((iHashCode * 37) + 4) * 53) + Internal.hashLong(getTimestamp());
                }
                int iHashCode2 = (iHashCode * 29) + this.unknownFields.hashCode();
                this.memoizedHashCode = iHashCode2;
                return iHashCode2;
            }

            @Override // com.google.protobuf.MessageLite, com.google.protobuf.Message
            public Builder newBuilderForType() {
                return newBuilder();
            }

            @Override // com.google.protobuf.MessageLite, com.google.protobuf.Message
            public Builder toBuilder() {
                return this == DEFAULT_INSTANCE ? new Builder() : new Builder().mergeFrom(this);
            }

            /* JADX INFO: Access modifiers changed from: protected */
            @Override // com.google.protobuf.GeneratedMessageV3
            public Builder newBuilderForType(GeneratedMessageV3.BuilderParent builderParent) {
                return new Builder(builderParent);
            }

            @Override // com.google.protobuf.GeneratedMessageV3, com.google.protobuf.MessageLite, com.google.protobuf.Message
            public Parser<SensorEvent> getParserForType() {
                return PARSER;
            }

            @Override // com.google.protobuf.MessageLiteOrBuilder, com.google.protobuf.MessageOrBuilder
            public SensorEvent getDefaultInstanceForType() {
                return DEFAULT_INSTANCE;
            }

            public enum Type implements ProtocolMessageEnum {
                ACCELEROMETER(1),
                GYROSCOPE(4),
                LIGHT(5),
                PROXIMITY(8),
                ROTATION_VECTOR(11);

                public static final int ACCELEROMETER_VALUE = 1;
                public static final int GYROSCOPE_VALUE = 4;
                public static final int LIGHT_VALUE = 5;
                public static final int PROXIMITY_VALUE = 8;
                public static final int ROTATION_VECTOR_VALUE = 11;
                private final int value;
                private static final Internal.EnumLiteMap<Type> internalValueMap = new Internal.EnumLiteMap<Type>() { // from class: com.android.systemui.statusbar.phone.nano.TouchAnalyticsProto.Session.SensorEvent.Type.1
                    @Override // com.google.protobuf.Internal.EnumLiteMap
                    public Type findValueByNumber(int i) {
                        return Type.forNumber(i);
                    }
                };
                private static final Type[] VALUES = values();

                Type(int i) {
                    this.value = i;
                }

                @Deprecated
                public static Type valueOf(int i) {
                    return forNumber(i);
                }

                public static Type forNumber(int i) {
                    if (i == 1) {
                        return ACCELEROMETER;
                    }
                    if (i == 8) {
                        return PROXIMITY;
                    }
                    if (i == 11) {
                        return ROTATION_VECTOR;
                    }
                    if (i == 4) {
                        return GYROSCOPE;
                    }
                    if (i != 5) {
                        return null;
                    }
                    return LIGHT;
                }

                public static Internal.EnumLiteMap<Type> internalGetValueMap() {
                    return internalValueMap;
                }

                public static final Descriptors.EnumDescriptor getDescriptor() {
                    return SensorEvent.getDescriptor().getEnumTypes().get(0);
                }

                public static Type valueOf(Descriptors.EnumValueDescriptor enumValueDescriptor) {
                    if (enumValueDescriptor.getType() != getDescriptor()) {
                        throw new IllegalArgumentException("EnumValueDescriptor is not for this type.");
                    }
                    return VALUES[enumValueDescriptor.getIndex()];
                }

                @Override // com.google.protobuf.ProtocolMessageEnum, com.google.protobuf.Internal.EnumLite
                public final int getNumber() {
                    return this.value;
                }

                @Override // com.google.protobuf.ProtocolMessageEnum
                public final Descriptors.EnumValueDescriptor getValueDescriptor() {
                    return getDescriptor().getValues().get(ordinal());
                }

                @Override // com.google.protobuf.ProtocolMessageEnum
                public final Descriptors.EnumDescriptor getDescriptorForType() {
                    return getDescriptor();
                }
            }

            public static final class Builder extends GeneratedMessageV3.Builder<Builder> implements SensorEventOrBuilder {
                private int bitField0_;
                private long timeOffsetNanos_;
                private long timestamp_;
                private int type_;
                private List<Float> zvalues_;

                @Override // com.google.protobuf.GeneratedMessageV3.Builder, com.google.protobuf.MessageLiteOrBuilder
                public final boolean isInitialized() {
                    return true;
                }

                private Builder() {
                    this.type_ = 1;
                    this.zvalues_ = Collections.emptyList();
                    maybeForceBuilderInitialization();
                }

                private Builder(GeneratedMessageV3.BuilderParent builderParent) {
                    super(builderParent);
                    this.type_ = 1;
                    this.zvalues_ = Collections.emptyList();
                    maybeForceBuilderInitialization();
                }

                public static final Descriptors.Descriptor getDescriptor() {
                    return TouchAnalyticsProto.internal_static_systemui_Session_SensorEvent_descriptor;
                }

                @Override // com.google.protobuf.GeneratedMessageV3.Builder
                protected GeneratedMessageV3.FieldAccessorTable internalGetFieldAccessorTable() {
                    return TouchAnalyticsProto.internal_static_systemui_Session_SensorEvent_fieldAccessorTable.ensureFieldAccessorsInitialized(SensorEvent.class, Builder.class);
                }

                private void maybeForceBuilderInitialization() {
                    boolean unused = SensorEvent.alwaysUseFieldBuilders;
                }

                @Override // com.google.protobuf.GeneratedMessageV3.Builder, com.google.protobuf.AbstractMessage.Builder, com.google.protobuf.MessageLite.Builder, com.google.protobuf.Message.Builder
                public Builder clear() {
                    super.clear();
                    this.type_ = 1;
                    this.bitField0_ &= -2;
                    this.timeOffsetNanos_ = 0L;
                    this.bitField0_ &= -3;
                    this.zvalues_ = Collections.emptyList();
                    this.bitField0_ &= -5;
                    this.timestamp_ = 0L;
                    this.bitField0_ &= -9;
                    return this;
                }

                @Override // com.google.protobuf.GeneratedMessageV3.Builder, com.google.protobuf.Message.Builder, com.google.protobuf.MessageOrBuilder
                public Descriptors.Descriptor getDescriptorForType() {
                    return TouchAnalyticsProto.internal_static_systemui_Session_SensorEvent_descriptor;
                }

                @Override // com.google.protobuf.MessageLiteOrBuilder, com.google.protobuf.MessageOrBuilder
                public SensorEvent getDefaultInstanceForType() {
                    return SensorEvent.getDefaultInstance();
                }

                @Override // com.google.protobuf.MessageLite.Builder, com.google.protobuf.Message.Builder
                public SensorEvent build() {
                    SensorEvent sensorEventBuildPartial = buildPartial();
                    if (sensorEventBuildPartial.isInitialized()) {
                        return sensorEventBuildPartial;
                    }
                    throw newUninitializedMessageException((Message) sensorEventBuildPartial);
                }

                @Override // com.google.protobuf.MessageLite.Builder, com.google.protobuf.Message.Builder
                public SensorEvent buildPartial() {
                    SensorEvent sensorEvent = new SensorEvent(this);
                    int i = this.bitField0_;
                    int i2 = (i & 1) != 1 ? 0 : 1;
                    sensorEvent.type = this.type_;
                    if ((i & 2) == 2) {
                        i2 |= 2;
                    }
                    sensorEvent.timeOffsetNanos = this.timeOffsetNanos_;
                    if ((this.bitField0_ & 4) == 4) {
                        this.zvalues_ = Collections.unmodifiableList(this.zvalues_);
                        this.bitField0_ &= -5;
                    }
                    sensorEvent.zvalues = this.zvalues_;
                    if ((i & 8) == 8) {
                        i2 |= 4;
                    }
                    sensorEvent.timestamp = this.timestamp_;
                    sensorEvent.bitField0 = i2;
                    onBuilt();
                    return sensorEvent;
                }

                @Override // com.google.protobuf.GeneratedMessageV3.Builder, com.google.protobuf.AbstractMessage.Builder, com.google.protobuf.AbstractMessageLite.Builder
                /* JADX INFO: renamed from: clone */
                public Builder mo26clone() {
                    return (Builder) super.mo26clone();
                }

                @Override // com.google.protobuf.GeneratedMessageV3.Builder, com.google.protobuf.Message.Builder
                public Builder setField(Descriptors.FieldDescriptor fieldDescriptor, Object obj) {
                    return (Builder) super.setField(fieldDescriptor, obj);
                }

                @Override // com.google.protobuf.GeneratedMessageV3.Builder, com.google.protobuf.Message.Builder
                public Builder clearField(Descriptors.FieldDescriptor fieldDescriptor) {
                    return (Builder) super.clearField(fieldDescriptor);
                }

                @Override // com.google.protobuf.GeneratedMessageV3.Builder, com.google.protobuf.AbstractMessage.Builder, com.google.protobuf.Message.Builder
                public Builder clearOneof(Descriptors.OneofDescriptor oneofDescriptor) {
                    return (Builder) super.clearOneof(oneofDescriptor);
                }

                @Override // com.google.protobuf.GeneratedMessageV3.Builder, com.google.protobuf.Message.Builder
                public Builder setRepeatedField(Descriptors.FieldDescriptor fieldDescriptor, int i, Object obj) {
                    return (Builder) super.setRepeatedField(fieldDescriptor, i, obj);
                }

                @Override // com.google.protobuf.GeneratedMessageV3.Builder, com.google.protobuf.Message.Builder
                public Builder addRepeatedField(Descriptors.FieldDescriptor fieldDescriptor, Object obj) {
                    return (Builder) super.addRepeatedField(fieldDescriptor, obj);
                }

                @Override // com.google.protobuf.AbstractMessage.Builder, com.google.protobuf.Message.Builder
                public Builder mergeFrom(Message message) {
                    if (message instanceof SensorEvent) {
                        return mergeFrom((SensorEvent) message);
                    }
                    super.mergeFrom(message);
                    return this;
                }

                public Builder mergeFrom(SensorEvent sensorEvent) {
                    if (sensorEvent == SensorEvent.getDefaultInstance()) {
                        return this;
                    }
                    if (sensorEvent.hasType()) {
                        setType(sensorEvent.getType());
                    }
                    if (sensorEvent.hasTimeOffsetNanos()) {
                        setTimeOffsetNanos(sensorEvent.getTimeOffsetNanos());
                    }
                    if (!sensorEvent.zvalues.isEmpty()) {
                        if (this.zvalues_.isEmpty()) {
                            this.zvalues_ = sensorEvent.zvalues;
                            this.bitField0_ &= -5;
                        } else {
                            ensureZvaluesIsMutable();
                            this.zvalues_.addAll(sensorEvent.zvalues);
                        }
                        onChanged();
                    }
                    if (sensorEvent.hasTimestamp()) {
                        setTimestamp(sensorEvent.getTimestamp());
                    }
                    mergeUnknownFields(sensorEvent.unknownFields);
                    onChanged();
                    return this;
                }

                /* JADX WARN: Code duplicated, block: B:16:0x0021  */
                @Override // com.google.protobuf.AbstractMessage.Builder, com.google.protobuf.AbstractMessageLite.Builder, com.google.protobuf.MessageLite.Builder, com.google.protobuf.Message.Builder
                public Builder mergeFrom(CodedInputStream codedInputStream, ExtensionRegistryLite extensionRegistryLite) throws Throwable {
                    SensorEvent sensorEvent = null;
                    try {
                        try {
                            SensorEvent partialFrom = SensorEvent.PARSER.parsePartialFrom(codedInputStream, extensionRegistryLite);
                            if (partialFrom != null) {
                                mergeFrom(partialFrom);
                            }
                            return this;
                        } catch (Throwable th) {
                            th = th;
                            if (sensorEvent != null) {
                                mergeFrom(sensorEvent);
                            }
                            throw th;
                        }
                    } catch (InvalidProtocolBufferException e) {
                        SensorEvent sensorEvent2 = (SensorEvent) e.getUnfinishedMessage();
                        try {
                            throw e.unwrapIOException();
                        } catch (Throwable th2) {
                            th = th2;
                            sensorEvent = sensorEvent2;
                            if (sensorEvent != null) {
                                mergeFrom(sensorEvent);
                            }
                            throw th;
                        }
                    }
                }

                @Override // com.android.systemui.statusbar.phone.nano.TouchAnalyticsProto.Session.SensorEventOrBuilder
                public boolean hasType() {
                    return (this.bitField0_ & 1) == 1;
                }

                @Override // com.android.systemui.statusbar.phone.nano.TouchAnalyticsProto.Session.SensorEventOrBuilder
                public Type getType() {
                    Type typeValueOf = Type.valueOf(this.type_);
                    return typeValueOf == null ? Type.ACCELEROMETER : typeValueOf;
                }

                public Builder setType(Type type) {
                    if (type == null) {
                        throw new NullPointerException();
                    }
                    this.bitField0_ |= 1;
                    this.type_ = type.getNumber();
                    onChanged();
                    return this;
                }

                public Builder clearType() {
                    this.bitField0_ &= -2;
                    this.type_ = 1;
                    onChanged();
                    return this;
                }

                @Override // com.android.systemui.statusbar.phone.nano.TouchAnalyticsProto.Session.SensorEventOrBuilder
                public boolean hasTimeOffsetNanos() {
                    return (this.bitField0_ & 2) == 2;
                }

                @Override // com.android.systemui.statusbar.phone.nano.TouchAnalyticsProto.Session.SensorEventOrBuilder
                public long getTimeOffsetNanos() {
                    return this.timeOffsetNanos_;
                }

                public Builder setTimeOffsetNanos(long j) {
                    this.bitField0_ |= 2;
                    this.timeOffsetNanos_ = j;
                    onChanged();
                    return this;
                }

                public Builder clearTimeOffsetNanos() {
                    this.bitField0_ &= -3;
                    this.timeOffsetNanos_ = 0L;
                    onChanged();
                    return this;
                }

                private void ensureZvaluesIsMutable() {
                    if ((this.bitField0_ & 4) != 4) {
                        this.zvalues_ = new ArrayList(this.zvalues_);
                        this.bitField0_ |= 4;
                    }
                }

                @Override // com.android.systemui.statusbar.phone.nano.TouchAnalyticsProto.Session.SensorEventOrBuilder
                public List<Float> getZvaluesList() {
                    return Collections.unmodifiableList(this.zvalues_);
                }

                @Override // com.android.systemui.statusbar.phone.nano.TouchAnalyticsProto.Session.SensorEventOrBuilder
                public int getZvaluesCount() {
                    return this.zvalues_.size();
                }

                @Override // com.android.systemui.statusbar.phone.nano.TouchAnalyticsProto.Session.SensorEventOrBuilder
                public float getZvalues(int i) {
                    return this.zvalues_.get(i).floatValue();
                }

                public Builder setZvalues(int i, float f) {
                    ensureZvaluesIsMutable();
                    this.zvalues_.set(i, Float.valueOf(f));
                    onChanged();
                    return this;
                }

                public Builder addZvalues(float f) {
                    ensureZvaluesIsMutable();
                    this.zvalues_.add(Float.valueOf(f));
                    onChanged();
                    return this;
                }

                public Builder addAllZvalues(Iterable<? extends Float> iterable) {
                    ensureZvaluesIsMutable();
                    AbstractMessageLite.Builder.addAll((Iterable) iterable, (List) this.zvalues_);
                    onChanged();
                    return this;
                }

                public Builder clearZvalues() {
                    this.zvalues_ = Collections.emptyList();
                    this.bitField0_ &= -5;
                    onChanged();
                    return this;
                }

                @Override // com.android.systemui.statusbar.phone.nano.TouchAnalyticsProto.Session.SensorEventOrBuilder
                public boolean hasTimestamp() {
                    return (this.bitField0_ & 8) == 8;
                }

                @Override // com.android.systemui.statusbar.phone.nano.TouchAnalyticsProto.Session.SensorEventOrBuilder
                public long getTimestamp() {
                    return this.timestamp_;
                }

                public Builder setTimestamp(long j) {
                    this.bitField0_ |= 8;
                    this.timestamp_ = j;
                    onChanged();
                    return this;
                }

                public Builder clearTimestamp() {
                    this.bitField0_ &= -9;
                    this.timestamp_ = 0L;
                    onChanged();
                    return this;
                }

                @Override // com.google.protobuf.GeneratedMessageV3.Builder, com.google.protobuf.Message.Builder
                public final Builder setUnknownFields(UnknownFieldSet unknownFieldSet) {
                    return (Builder) super.setUnknownFields(unknownFieldSet);
                }

                @Override // com.google.protobuf.GeneratedMessageV3.Builder, com.google.protobuf.AbstractMessage.Builder, com.google.protobuf.Message.Builder
                public final Builder mergeUnknownFields(UnknownFieldSet unknownFieldSet) {
                    return (Builder) super.mergeUnknownFields(unknownFieldSet);
                }
            }
        }

        public static final class PhoneEvent extends GeneratedMessageV3 implements PhoneEventOrBuilder {
            public static final int TIMEOFFSETNANOS_FIELD_NUMBER = 2;
            public static final int TYPE_FIELD_NUMBER = 1;
            private static final long serialVersionUID = 0;
            public int bitField0;
            public byte memoizedIsInitialized;
            public long timeOffsetNanos;
            public int type;

            @Deprecated
            public static final Parser<PhoneEvent> PARSER = new AbstractParser<PhoneEvent>() { // from class: com.android.systemui.statusbar.phone.nano.TouchAnalyticsProto.Session.PhoneEvent.1
                @Override // com.google.protobuf.Parser
                public PhoneEvent parsePartialFrom(CodedInputStream codedInputStream, ExtensionRegistryLite extensionRegistryLite) throws InvalidProtocolBufferException {
                    return new PhoneEvent(codedInputStream, extensionRegistryLite);
                }
            };
            private static final PhoneEvent DEFAULT_INSTANCE = new PhoneEvent();

            private PhoneEvent(GeneratedMessageV3.Builder<?> builder) {
                super(builder);
                this.memoizedIsInitialized = (byte) -1;
            }

            public PhoneEvent() {
                this.memoizedIsInitialized = (byte) -1;
                this.type = 0;
                this.timeOffsetNanos = 0L;
            }

            public PhoneEvent(CodedInputStream codedInputStream, ExtensionRegistryLite extensionRegistryLite) throws InvalidProtocolBufferException {
                this();
                if (extensionRegistryLite == null) {
                    throw new NullPointerException();
                }
                UnknownFieldSet.Builder builderNewBuilder = UnknownFieldSet.newBuilder();
                boolean z = false;
                while (!z) {
                    try {
                        try {
                            int tag = codedInputStream.readTag();
                            if (tag != 0) {
                                if (tag == 8) {
                                    int i = codedInputStream.readEnum();
                                    if (Type.valueOf(i) == null) {
                                        builderNewBuilder.mergeVarintField(1, i);
                                    } else {
                                        this.bitField0 = 1 | this.bitField0;
                                        this.type = i;
                                    }
                                } else if (tag == 16) {
                                    this.bitField0 |= 2;
                                    this.timeOffsetNanos = codedInputStream.readUInt64();
                                } else if (!parseUnknownField(codedInputStream, builderNewBuilder, extensionRegistryLite, tag)) {
                                }
                            }
                            z = true;
                        } catch (InvalidProtocolBufferException e) {
                            throw e.setUnfinishedMessage(this);
                        } catch (IOException e2) {
                            throw new InvalidProtocolBufferException(e2).setUnfinishedMessage(this);
                        }
                    } catch (Throwable th) {
                        this.unknownFields = builderNewBuilder.build();
                        makeExtensionsImmutable();
                        throw th;
                    }
                }
                this.unknownFields = builderNewBuilder.build();
                makeExtensionsImmutable();
            }

            public static final Descriptors.Descriptor getDescriptor() {
                return TouchAnalyticsProto.internal_static_systemui_Session_PhoneEvent_descriptor;
            }

            public static PhoneEvent parseFrom(ByteBuffer byteBuffer) throws InvalidProtocolBufferException {
                return PARSER.parseFrom(byteBuffer);
            }

            public static PhoneEvent parseFrom(ByteBuffer byteBuffer, ExtensionRegistryLite extensionRegistryLite) throws InvalidProtocolBufferException {
                return PARSER.parseFrom(byteBuffer, extensionRegistryLite);
            }

            public static PhoneEvent parseFrom(ByteString byteString) throws InvalidProtocolBufferException {
                return PARSER.parseFrom(byteString);
            }

            public static PhoneEvent parseFrom(ByteString byteString, ExtensionRegistryLite extensionRegistryLite) throws InvalidProtocolBufferException {
                return PARSER.parseFrom(byteString, extensionRegistryLite);
            }

            public static PhoneEvent parseFrom(byte[] bArr) throws InvalidProtocolBufferException {
                return PARSER.parseFrom(bArr);
            }

            public static PhoneEvent parseFrom(byte[] bArr, ExtensionRegistryLite extensionRegistryLite) throws InvalidProtocolBufferException {
                return PARSER.parseFrom(bArr, extensionRegistryLite);
            }

            public static PhoneEvent parseFrom(InputStream inputStream) throws IOException {
                return (PhoneEvent) GeneratedMessageV3.parseWithIOException(PARSER, inputStream);
            }

            public static PhoneEvent parseFrom(InputStream inputStream, ExtensionRegistryLite extensionRegistryLite) throws IOException {
                return (PhoneEvent) GeneratedMessageV3.parseWithIOException(PARSER, inputStream, extensionRegistryLite);
            }

            public static PhoneEvent parseDelimitedFrom(InputStream inputStream) throws IOException {
                return (PhoneEvent) GeneratedMessageV3.parseDelimitedWithIOException(PARSER, inputStream);
            }

            public static PhoneEvent parseDelimitedFrom(InputStream inputStream, ExtensionRegistryLite extensionRegistryLite) throws IOException {
                return (PhoneEvent) GeneratedMessageV3.parseDelimitedWithIOException(PARSER, inputStream, extensionRegistryLite);
            }

            public static PhoneEvent parseFrom(CodedInputStream codedInputStream) throws IOException {
                return (PhoneEvent) GeneratedMessageV3.parseWithIOException(PARSER, codedInputStream);
            }

            public static PhoneEvent parseFrom(CodedInputStream codedInputStream, ExtensionRegistryLite extensionRegistryLite) throws IOException {
                return (PhoneEvent) GeneratedMessageV3.parseWithIOException(PARSER, codedInputStream, extensionRegistryLite);
            }

            public static Builder newBuilder() {
                return DEFAULT_INSTANCE.toBuilder();
            }

            public static Builder newBuilder(PhoneEvent phoneEvent) {
                return DEFAULT_INSTANCE.toBuilder().mergeFrom(phoneEvent);
            }

            public static PhoneEvent getDefaultInstance() {
                return DEFAULT_INSTANCE;
            }

            public static Parser<PhoneEvent> parser() {
                return PARSER;
            }

            @Override // com.google.protobuf.GeneratedMessageV3, com.google.protobuf.MessageOrBuilder
            public final UnknownFieldSet getUnknownFields() {
                return this.unknownFields;
            }

            @Override // com.google.protobuf.GeneratedMessageV3
            protected GeneratedMessageV3.FieldAccessorTable internalGetFieldAccessorTable() {
                return TouchAnalyticsProto.internal_static_systemui_Session_PhoneEvent_fieldAccessorTable.ensureFieldAccessorsInitialized(PhoneEvent.class, Builder.class);
            }

            @Override // com.android.systemui.statusbar.phone.nano.TouchAnalyticsProto.Session.PhoneEventOrBuilder
            public boolean hasType() {
                return (this.bitField0 & 1) == 1;
            }

            @Override // com.android.systemui.statusbar.phone.nano.TouchAnalyticsProto.Session.PhoneEventOrBuilder
            public Type getType() {
                Type typeValueOf = Type.valueOf(this.type);
                return typeValueOf == null ? Type.ON_SCREEN_ON : typeValueOf;
            }

            @Override // com.android.systemui.statusbar.phone.nano.TouchAnalyticsProto.Session.PhoneEventOrBuilder
            public boolean hasTimeOffsetNanos() {
                return (this.bitField0 & 2) == 2;
            }

            @Override // com.android.systemui.statusbar.phone.nano.TouchAnalyticsProto.Session.PhoneEventOrBuilder
            public long getTimeOffsetNanos() {
                return this.timeOffsetNanos;
            }

            @Override // com.google.protobuf.GeneratedMessageV3, com.google.protobuf.AbstractMessage, com.google.protobuf.MessageLiteOrBuilder
            public final boolean isInitialized() {
                byte b = this.memoizedIsInitialized;
                if (b == 1) {
                    return true;
                }
                if (b == 0) {
                    return false;
                }
                this.memoizedIsInitialized = (byte) 1;
                return true;
            }

            @Override // com.google.protobuf.GeneratedMessageV3, com.google.protobuf.AbstractMessage, com.google.protobuf.MessageLite
            public void writeTo(CodedOutputStream codedOutputStream) throws IOException {
                if ((this.bitField0 & 1) == 1) {
                    codedOutputStream.writeEnum(1, this.type);
                }
                if ((this.bitField0 & 2) == 2) {
                    codedOutputStream.writeUInt64(2, this.timeOffsetNanos);
                }
                this.unknownFields.writeTo(codedOutputStream);
            }

            @Override // com.google.protobuf.GeneratedMessageV3, com.google.protobuf.AbstractMessage, com.google.protobuf.MessageLite
            public int getSerializedSize() {
                int i = this.memoizedSize;
                if (i != -1) {
                    return i;
                }
                int iComputeEnumSize = (this.bitField0 & 1) == 1 ? 0 + CodedOutputStream.computeEnumSize(1, this.type) : 0;
                if ((this.bitField0 & 2) == 2) {
                    iComputeEnumSize += CodedOutputStream.computeUInt64Size(2, this.timeOffsetNanos);
                }
                int serializedSize = iComputeEnumSize + this.unknownFields.getSerializedSize();
                this.memoizedSize = serializedSize;
                return serializedSize;
            }

            @Override // com.google.protobuf.AbstractMessage, com.google.protobuf.Message
            public boolean equals(Object obj) {
                if (obj == this) {
                    return true;
                }
                if (!(obj instanceof PhoneEvent)) {
                    return super.equals(obj);
                }
                PhoneEvent phoneEvent = (PhoneEvent) obj;
                boolean z = hasType() == phoneEvent.hasType();
                if (hasType()) {
                    z = z && this.type == phoneEvent.type;
                }
                boolean z2 = z && hasTimeOffsetNanos() == phoneEvent.hasTimeOffsetNanos();
                if (hasTimeOffsetNanos()) {
                    z2 = z2 && getTimeOffsetNanos() == phoneEvent.getTimeOffsetNanos();
                }
                return z2 && this.unknownFields.equals(phoneEvent.unknownFields);
            }

            @Override // com.google.protobuf.AbstractMessage, com.google.protobuf.Message
            public int hashCode() {
                if (this.memoizedHashCode != 0) {
                    return this.memoizedHashCode;
                }
                int iHashCode = 779 + getDescriptor().hashCode();
                if (hasType()) {
                    iHashCode = (((iHashCode * 37) + 1) * 53) + this.type;
                }
                if (hasTimeOffsetNanos()) {
                    iHashCode = (((iHashCode * 37) + 2) * 53) + Internal.hashLong(getTimeOffsetNanos());
                }
                int iHashCode2 = (iHashCode * 29) + this.unknownFields.hashCode();
                this.memoizedHashCode = iHashCode2;
                return iHashCode2;
            }

            @Override // com.google.protobuf.MessageLite, com.google.protobuf.Message
            public Builder newBuilderForType() {
                return newBuilder();
            }

            @Override // com.google.protobuf.MessageLite, com.google.protobuf.Message
            public Builder toBuilder() {
                return this == DEFAULT_INSTANCE ? new Builder() : new Builder().mergeFrom(this);
            }

            /* JADX INFO: Access modifiers changed from: protected */
            @Override // com.google.protobuf.GeneratedMessageV3
            public Builder newBuilderForType(GeneratedMessageV3.BuilderParent builderParent) {
                return new Builder(builderParent);
            }

            @Override // com.google.protobuf.GeneratedMessageV3, com.google.protobuf.MessageLite, com.google.protobuf.Message
            public Parser<PhoneEvent> getParserForType() {
                return PARSER;
            }

            @Override // com.google.protobuf.MessageLiteOrBuilder, com.google.protobuf.MessageOrBuilder
            public PhoneEvent getDefaultInstanceForType() {
                return DEFAULT_INSTANCE;
            }

            public enum Type implements ProtocolMessageEnum {
                ON_SCREEN_ON(0),
                ON_SCREEN_ON_FROM_TOUCH(1),
                ON_SCREEN_OFF(2),
                ON_SUCCESSFUL_UNLOCK(3),
                ON_BOUNCER_SHOWN(4),
                ON_BOUNCER_HIDDEN(5),
                ON_QS_DOWN(6),
                SET_QS_EXPANDED_TRUE(7),
                SET_QS_EXPANDED_FALSE(8),
                ON_TRACKING_STARTED(9),
                ON_TRACKING_STOPPED(10),
                ON_NOTIFICATION_ACTIVE(11),
                ON_NOTIFICATION_INACTIVE(12),
                ON_NOTIFICATION_DOUBLE_TAP(13),
                SET_NOTIFICATION_EXPANDED(14),
                RESET_NOTIFICATION_EXPANDED(15),
                ON_NOTIFICATION_START_DRAGGING_DOWN(16),
                ON_NOTIFICATION_STOP_DRAGGING_DOWN(17),
                ON_NOTIFICATION_DISMISSED(18),
                ON_NOTIFICATION_START_DISMISSING(19),
                ON_NOTIFICATION_STOP_DISMISSING(20),
                ON_RIGHT_AFFORDANCE_SWIPING_STARTED(21),
                ON_LEFT_AFFORDANCE_SWIPING_STARTED(22),
                ON_AFFORDANCE_SWIPING_ABORTED(23),
                ON_CAMERA_ON(24),
                ON_LEFT_AFFORDANCE_ON(25),
                ON_UNLOCK_HINT_STARTED(26),
                ON_CAMERA_HINT_STARTED(27),
                ON_LEFT_AFFORDANCE_HINT_STARTED(28);

                public static final int ON_AFFORDANCE_SWIPING_ABORTED_VALUE = 23;
                public static final int ON_BOUNCER_HIDDEN_VALUE = 5;
                public static final int ON_BOUNCER_SHOWN_VALUE = 4;
                public static final int ON_CAMERA_HINT_STARTED_VALUE = 27;
                public static final int ON_CAMERA_ON_VALUE = 24;
                public static final int ON_LEFT_AFFORDANCE_HINT_STARTED_VALUE = 28;
                public static final int ON_LEFT_AFFORDANCE_ON_VALUE = 25;
                public static final int ON_LEFT_AFFORDANCE_SWIPING_STARTED_VALUE = 22;
                public static final int ON_NOTIFICATION_ACTIVE_VALUE = 11;
                public static final int ON_NOTIFICATION_DISMISSED_VALUE = 18;
                public static final int ON_NOTIFICATION_DOUBLE_TAP_VALUE = 13;
                public static final int ON_NOTIFICATION_INACTIVE_VALUE = 12;
                public static final int ON_NOTIFICATION_START_DISMISSING_VALUE = 19;
                public static final int ON_NOTIFICATION_START_DRAGGING_DOWN_VALUE = 16;
                public static final int ON_NOTIFICATION_STOP_DISMISSING_VALUE = 20;
                public static final int ON_NOTIFICATION_STOP_DRAGGING_DOWN_VALUE = 17;
                public static final int ON_QS_DOWN_VALUE = 6;
                public static final int ON_RIGHT_AFFORDANCE_SWIPING_STARTED_VALUE = 21;
                public static final int ON_SCREEN_OFF_VALUE = 2;
                public static final int ON_SCREEN_ON_FROM_TOUCH_VALUE = 1;
                public static final int ON_SCREEN_ON_VALUE = 0;
                public static final int ON_SUCCESSFUL_UNLOCK_VALUE = 3;
                public static final int ON_TRACKING_STARTED_VALUE = 9;
                public static final int ON_TRACKING_STOPPED_VALUE = 10;
                public static final int ON_UNLOCK_HINT_STARTED_VALUE = 26;
                public static final int RESET_NOTIFICATION_EXPANDED_VALUE = 15;
                public static final int SET_NOTIFICATION_EXPANDED_VALUE = 14;
                public static final int SET_QS_EXPANDED_FALSE_VALUE = 8;
                public static final int SET_QS_EXPANDED_TRUE_VALUE = 7;
                private final int value;
                private static final Internal.EnumLiteMap<Type> internalValueMap = new Internal.EnumLiteMap<Type>() { // from class: com.android.systemui.statusbar.phone.nano.TouchAnalyticsProto.Session.PhoneEvent.Type.1
                    @Override // com.google.protobuf.Internal.EnumLiteMap
                    public Type findValueByNumber(int i) {
                        return Type.forNumber(i);
                    }
                };
                private static final Type[] VALUES = values();

                Type(int i) {
                    this.value = i;
                }

                @Deprecated
                public static Type valueOf(int i) {
                    return forNumber(i);
                }

                public static Type forNumber(int i) {
                    switch (i) {
                        case 0:
                            return ON_SCREEN_ON;
                        case 1:
                            return ON_SCREEN_ON_FROM_TOUCH;
                        case 2:
                            return ON_SCREEN_OFF;
                        case 3:
                            return ON_SUCCESSFUL_UNLOCK;
                        case 4:
                            return ON_BOUNCER_SHOWN;
                        case 5:
                            return ON_BOUNCER_HIDDEN;
                        case 6:
                            return ON_QS_DOWN;
                        case 7:
                            return SET_QS_EXPANDED_TRUE;
                        case 8:
                            return SET_QS_EXPANDED_FALSE;
                        case 9:
                            return ON_TRACKING_STARTED;
                        case 10:
                            return ON_TRACKING_STOPPED;
                        case 11:
                            return ON_NOTIFICATION_ACTIVE;
                        case 12:
                            return ON_NOTIFICATION_INACTIVE;
                        case 13:
                            return ON_NOTIFICATION_DOUBLE_TAP;
                        case 14:
                            return SET_NOTIFICATION_EXPANDED;
                        case 15:
                            return RESET_NOTIFICATION_EXPANDED;
                        case 16:
                            return ON_NOTIFICATION_START_DRAGGING_DOWN;
                        case 17:
                            return ON_NOTIFICATION_STOP_DRAGGING_DOWN;
                        case 18:
                            return ON_NOTIFICATION_DISMISSED;
                        case 19:
                            return ON_NOTIFICATION_START_DISMISSING;
                        case 20:
                            return ON_NOTIFICATION_STOP_DISMISSING;
                        case 21:
                            return ON_RIGHT_AFFORDANCE_SWIPING_STARTED;
                        case 22:
                            return ON_LEFT_AFFORDANCE_SWIPING_STARTED;
                        case 23:
                            return ON_AFFORDANCE_SWIPING_ABORTED;
                        case 24:
                            return ON_CAMERA_ON;
                        case 25:
                            return ON_LEFT_AFFORDANCE_ON;
                        case 26:
                            return ON_UNLOCK_HINT_STARTED;
                        case 27:
                            return ON_CAMERA_HINT_STARTED;
                        case 28:
                            return ON_LEFT_AFFORDANCE_HINT_STARTED;
                        default:
                            return null;
                    }
                }

                public static Internal.EnumLiteMap<Type> internalGetValueMap() {
                    return internalValueMap;
                }

                public static final Descriptors.EnumDescriptor getDescriptor() {
                    return PhoneEvent.getDescriptor().getEnumTypes().get(0);
                }

                public static Type valueOf(Descriptors.EnumValueDescriptor enumValueDescriptor) {
                    if (enumValueDescriptor.getType() != getDescriptor()) {
                        throw new IllegalArgumentException("EnumValueDescriptor is not for this type.");
                    }
                    return VALUES[enumValueDescriptor.getIndex()];
                }

                @Override // com.google.protobuf.ProtocolMessageEnum, com.google.protobuf.Internal.EnumLite
                public final int getNumber() {
                    return this.value;
                }

                @Override // com.google.protobuf.ProtocolMessageEnum
                public final Descriptors.EnumValueDescriptor getValueDescriptor() {
                    return getDescriptor().getValues().get(ordinal());
                }

                @Override // com.google.protobuf.ProtocolMessageEnum
                public final Descriptors.EnumDescriptor getDescriptorForType() {
                    return getDescriptor();
                }
            }

            public static final class Builder extends GeneratedMessageV3.Builder<Builder> implements PhoneEventOrBuilder {
                private int bitField0_;
                private long timeOffsetNanos_;
                private int type_;

                @Override // com.google.protobuf.GeneratedMessageV3.Builder, com.google.protobuf.MessageLiteOrBuilder
                public final boolean isInitialized() {
                    return true;
                }

                private Builder() {
                    this.type_ = 0;
                    maybeForceBuilderInitialization();
                }

                private Builder(GeneratedMessageV3.BuilderParent builderParent) {
                    super(builderParent);
                    this.type_ = 0;
                    maybeForceBuilderInitialization();
                }

                public static final Descriptors.Descriptor getDescriptor() {
                    return TouchAnalyticsProto.internal_static_systemui_Session_PhoneEvent_descriptor;
                }

                @Override // com.google.protobuf.GeneratedMessageV3.Builder
                protected GeneratedMessageV3.FieldAccessorTable internalGetFieldAccessorTable() {
                    return TouchAnalyticsProto.internal_static_systemui_Session_PhoneEvent_fieldAccessorTable.ensureFieldAccessorsInitialized(PhoneEvent.class, Builder.class);
                }

                private void maybeForceBuilderInitialization() {
                    boolean unused = PhoneEvent.alwaysUseFieldBuilders;
                }

                @Override // com.google.protobuf.GeneratedMessageV3.Builder, com.google.protobuf.AbstractMessage.Builder, com.google.protobuf.MessageLite.Builder, com.google.protobuf.Message.Builder
                public Builder clear() {
                    super.clear();
                    this.type_ = 0;
                    this.bitField0_ &= -2;
                    this.timeOffsetNanos_ = 0L;
                    this.bitField0_ &= -3;
                    return this;
                }

                @Override // com.google.protobuf.GeneratedMessageV3.Builder, com.google.protobuf.Message.Builder, com.google.protobuf.MessageOrBuilder
                public Descriptors.Descriptor getDescriptorForType() {
                    return TouchAnalyticsProto.internal_static_systemui_Session_PhoneEvent_descriptor;
                }

                @Override // com.google.protobuf.MessageLiteOrBuilder, com.google.protobuf.MessageOrBuilder
                public PhoneEvent getDefaultInstanceForType() {
                    return PhoneEvent.getDefaultInstance();
                }

                @Override // com.google.protobuf.MessageLite.Builder, com.google.protobuf.Message.Builder
                public PhoneEvent build() {
                    PhoneEvent phoneEventBuildPartial = buildPartial();
                    if (phoneEventBuildPartial.isInitialized()) {
                        return phoneEventBuildPartial;
                    }
                    throw newUninitializedMessageException((Message) phoneEventBuildPartial);
                }

                @Override // com.google.protobuf.MessageLite.Builder, com.google.protobuf.Message.Builder
                public PhoneEvent buildPartial() {
                    PhoneEvent phoneEvent = new PhoneEvent(this);
                    int i = this.bitField0_;
                    int i2 = (i & 1) != 1 ? 0 : 1;
                    phoneEvent.type = this.type_;
                    if ((i & 2) == 2) {
                        i2 |= 2;
                    }
                    phoneEvent.timeOffsetNanos = this.timeOffsetNanos_;
                    phoneEvent.bitField0 = i2;
                    onBuilt();
                    return phoneEvent;
                }

                @Override // com.google.protobuf.GeneratedMessageV3.Builder, com.google.protobuf.AbstractMessage.Builder, com.google.protobuf.AbstractMessageLite.Builder
                /* JADX INFO: renamed from: clone */
                public Builder mo26clone() {
                    return (Builder) super.mo26clone();
                }

                @Override // com.google.protobuf.GeneratedMessageV3.Builder, com.google.protobuf.Message.Builder
                public Builder setField(Descriptors.FieldDescriptor fieldDescriptor, Object obj) {
                    return (Builder) super.setField(fieldDescriptor, obj);
                }

                @Override // com.google.protobuf.GeneratedMessageV3.Builder, com.google.protobuf.Message.Builder
                public Builder clearField(Descriptors.FieldDescriptor fieldDescriptor) {
                    return (Builder) super.clearField(fieldDescriptor);
                }

                @Override // com.google.protobuf.GeneratedMessageV3.Builder, com.google.protobuf.AbstractMessage.Builder, com.google.protobuf.Message.Builder
                public Builder clearOneof(Descriptors.OneofDescriptor oneofDescriptor) {
                    return (Builder) super.clearOneof(oneofDescriptor);
                }

                @Override // com.google.protobuf.GeneratedMessageV3.Builder, com.google.protobuf.Message.Builder
                public Builder setRepeatedField(Descriptors.FieldDescriptor fieldDescriptor, int i, Object obj) {
                    return (Builder) super.setRepeatedField(fieldDescriptor, i, obj);
                }

                @Override // com.google.protobuf.GeneratedMessageV3.Builder, com.google.protobuf.Message.Builder
                public Builder addRepeatedField(Descriptors.FieldDescriptor fieldDescriptor, Object obj) {
                    return (Builder) super.addRepeatedField(fieldDescriptor, obj);
                }

                @Override // com.google.protobuf.AbstractMessage.Builder, com.google.protobuf.Message.Builder
                public Builder mergeFrom(Message message) {
                    if (message instanceof PhoneEvent) {
                        return mergeFrom((PhoneEvent) message);
                    }
                    super.mergeFrom(message);
                    return this;
                }

                public Builder mergeFrom(PhoneEvent phoneEvent) {
                    if (phoneEvent == PhoneEvent.getDefaultInstance()) {
                        return this;
                    }
                    if (phoneEvent.hasType()) {
                        setType(phoneEvent.getType());
                    }
                    if (phoneEvent.hasTimeOffsetNanos()) {
                        setTimeOffsetNanos(phoneEvent.getTimeOffsetNanos());
                    }
                    mergeUnknownFields(phoneEvent.unknownFields);
                    onChanged();
                    return this;
                }

                /* JADX WARN: Code duplicated, block: B:16:0x0021  */
                @Override // com.google.protobuf.AbstractMessage.Builder, com.google.protobuf.AbstractMessageLite.Builder, com.google.protobuf.MessageLite.Builder, com.google.protobuf.Message.Builder
                public Builder mergeFrom(CodedInputStream codedInputStream, ExtensionRegistryLite extensionRegistryLite) throws Throwable {
                    PhoneEvent phoneEvent = null;
                    try {
                        try {
                            PhoneEvent partialFrom = PhoneEvent.PARSER.parsePartialFrom(codedInputStream, extensionRegistryLite);
                            if (partialFrom != null) {
                                mergeFrom(partialFrom);
                            }
                            return this;
                        } catch (Throwable th) {
                            th = th;
                            if (phoneEvent != null) {
                                mergeFrom(phoneEvent);
                            }
                            throw th;
                        }
                    } catch (InvalidProtocolBufferException e) {
                        PhoneEvent phoneEvent2 = (PhoneEvent) e.getUnfinishedMessage();
                        try {
                            throw e.unwrapIOException();
                        } catch (Throwable th2) {
                            th = th2;
                            phoneEvent = phoneEvent2;
                            if (phoneEvent != null) {
                                mergeFrom(phoneEvent);
                            }
                            throw th;
                        }
                    }
                }

                @Override // com.android.systemui.statusbar.phone.nano.TouchAnalyticsProto.Session.PhoneEventOrBuilder
                public boolean hasType() {
                    return (this.bitField0_ & 1) == 1;
                }

                @Override // com.android.systemui.statusbar.phone.nano.TouchAnalyticsProto.Session.PhoneEventOrBuilder
                public Type getType() {
                    Type typeValueOf = Type.valueOf(this.type_);
                    return typeValueOf == null ? Type.ON_SCREEN_ON : typeValueOf;
                }

                public Builder setType(Type type) {
                    if (type == null) {
                        throw new NullPointerException();
                    }
                    this.bitField0_ |= 1;
                    this.type_ = type.getNumber();
                    onChanged();
                    return this;
                }

                public Builder clearType() {
                    this.bitField0_ &= -2;
                    this.type_ = 0;
                    onChanged();
                    return this;
                }

                @Override // com.android.systemui.statusbar.phone.nano.TouchAnalyticsProto.Session.PhoneEventOrBuilder
                public boolean hasTimeOffsetNanos() {
                    return (this.bitField0_ & 2) == 2;
                }

                @Override // com.android.systemui.statusbar.phone.nano.TouchAnalyticsProto.Session.PhoneEventOrBuilder
                public long getTimeOffsetNanos() {
                    return this.timeOffsetNanos_;
                }

                public Builder setTimeOffsetNanos(long j) {
                    this.bitField0_ |= 2;
                    this.timeOffsetNanos_ = j;
                    onChanged();
                    return this;
                }

                public Builder clearTimeOffsetNanos() {
                    this.bitField0_ &= -3;
                    this.timeOffsetNanos_ = 0L;
                    onChanged();
                    return this;
                }

                @Override // com.google.protobuf.GeneratedMessageV3.Builder, com.google.protobuf.Message.Builder
                public final Builder setUnknownFields(UnknownFieldSet unknownFieldSet) {
                    return (Builder) super.setUnknownFields(unknownFieldSet);
                }

                @Override // com.google.protobuf.GeneratedMessageV3.Builder, com.google.protobuf.AbstractMessage.Builder, com.google.protobuf.Message.Builder
                public final Builder mergeUnknownFields(UnknownFieldSet unknownFieldSet) {
                    return (Builder) super.mergeUnknownFields(unknownFieldSet);
                }
            }
        }

        public static final class Builder extends GeneratedMessageV3.Builder<Builder> implements SessionOrBuilder {
            public int bitField0;
            public Object build;
            public Object deviceId;
            public long durationMillis;
            public List<PhoneEvent> phoneEvents;
            public RepeatedFieldBuilderV3<PhoneEvent, PhoneEvent.Builder, PhoneEventOrBuilder> phoneEventsBuilder;
            public int result;
            public List<SensorEvent> sensorEvents;
            public RepeatedFieldBuilderV3<SensorEvent, SensorEvent.Builder, SensorEventOrBuilder> sensorEventsBuilder;
            public long startTimestampMillis;
            public int touchAreaHeight;
            public int touchAreaWidth;
            public List<TouchEvent> touchEvents;
            public RepeatedFieldBuilderV3<TouchEvent, TouchEvent.Builder, TouchEventOrBuilder> touchEventsBuilder;
            public int type;

            @Override // com.google.protobuf.GeneratedMessageV3.Builder, com.google.protobuf.MessageLiteOrBuilder
            public final boolean isInitialized() {
                return true;
            }

            private Builder() {
                this.build = "";
                this.result = 0;
                this.touchEvents = Collections.emptyList();
                this.sensorEvents = Collections.emptyList();
                this.type = 0;
                this.phoneEvents = Collections.emptyList();
                this.deviceId = "";
                maybeForceBuilderInitialization();
            }

            private Builder(GeneratedMessageV3.BuilderParent builderParent) {
                super(builderParent);
                this.build = "";
                this.result = 0;
                this.touchEvents = Collections.emptyList();
                this.sensorEvents = Collections.emptyList();
                this.type = 0;
                this.phoneEvents = Collections.emptyList();
                this.deviceId = "";
                maybeForceBuilderInitialization();
            }

            public static final Descriptors.Descriptor getDescriptor() {
                return TouchAnalyticsProto.internal_static_systemui_Session_descriptor;
            }

            @Override // com.google.protobuf.GeneratedMessageV3.Builder
            protected GeneratedMessageV3.FieldAccessorTable internalGetFieldAccessorTable() {
                return TouchAnalyticsProto.internal_static_systemui_Session_fieldAccessorTable.ensureFieldAccessorsInitialized(Session.class, Builder.class);
            }

            private void maybeForceBuilderInitialization() {
                if (Session.alwaysUseFieldBuilders) {
                    getTouchEventsFieldBuilder();
                    getSensorEventsFieldBuilder();
                    getPhoneEventsFieldBuilder();
                }
            }

            @Override // com.google.protobuf.GeneratedMessageV3.Builder, com.google.protobuf.AbstractMessage.Builder, com.google.protobuf.MessageLite.Builder, com.google.protobuf.Message.Builder
            public Builder clear() {
                super.clear();
                this.startTimestampMillis = 0L;
                this.bitField0 &= -2;
                this.durationMillis = 0L;
                this.bitField0 &= -3;
                this.build = "";
                this.bitField0 &= -5;
                this.result = 0;
                this.bitField0 &= -9;
                RepeatedFieldBuilderV3<TouchEvent, TouchEvent.Builder, TouchEventOrBuilder> repeatedFieldBuilderV3 = this.touchEventsBuilder;
                if (repeatedFieldBuilderV3 == null) {
                    this.touchEvents = Collections.emptyList();
                    this.bitField0 &= -17;
                } else {
                    repeatedFieldBuilderV3.clear();
                }
                RepeatedFieldBuilderV3<SensorEvent, SensorEvent.Builder, SensorEventOrBuilder> repeatedFieldBuilderV4 = this.sensorEventsBuilder;
                if (repeatedFieldBuilderV4 == null) {
                    this.sensorEvents = Collections.emptyList();
                    this.bitField0 &= -33;
                } else {
                    repeatedFieldBuilderV4.clear();
                }
                this.touchAreaWidth = 0;
                this.bitField0 &= -65;
                this.touchAreaHeight = 0;
                this.bitField0 &= -129;
                this.type = 0;
                this.bitField0 &= -257;
                RepeatedFieldBuilderV3<PhoneEvent, PhoneEvent.Builder, PhoneEventOrBuilder> repeatedFieldBuilderV5 = this.phoneEventsBuilder;
                if (repeatedFieldBuilderV5 == null) {
                    this.phoneEvents = Collections.emptyList();
                    this.bitField0 &= -513;
                } else {
                    repeatedFieldBuilderV5.clear();
                }
                this.deviceId = "";
                this.bitField0 &= -1025;
                return this;
            }

            @Override // com.google.protobuf.GeneratedMessageV3.Builder, com.google.protobuf.Message.Builder, com.google.protobuf.MessageOrBuilder
            public Descriptors.Descriptor getDescriptorForType() {
                return TouchAnalyticsProto.internal_static_systemui_Session_descriptor;
            }

            @Override // com.google.protobuf.MessageLiteOrBuilder, com.google.protobuf.MessageOrBuilder
            public Session getDefaultInstanceForType() {
                return Session.getDefaultInstance();
            }

            @Override // com.google.protobuf.MessageLite.Builder, com.google.protobuf.Message.Builder
            public Session build() {
                Session sessionBuildPartial = buildPartial();
                if (sessionBuildPartial.isInitialized()) {
                    return sessionBuildPartial;
                }
                throw newUninitializedMessageException((Message) sessionBuildPartial);
            }

            @Override // com.google.protobuf.MessageLite.Builder, com.google.protobuf.Message.Builder
            public Session buildPartial() {
                Session session = new Session(this);
                int i = this.bitField0;
                int i2 = (i & 1) != 1 ? 0 : 1;
                session.startTimestampMillis = this.startTimestampMillis;
                if ((i & 2) == 2) {
                    i2 |= 2;
                }
                session.durationMillis = this.durationMillis;
                if ((i & 4) == 4) {
                    i2 |= 4;
                }
                session.build = this.build;
                if ((i & 8) == 8) {
                    i2 |= 8;
                }
                session.result = this.result;
                RepeatedFieldBuilderV3<TouchEvent, TouchEvent.Builder, TouchEventOrBuilder> repeatedFieldBuilderV3 = this.touchEventsBuilder;
                if (repeatedFieldBuilderV3 == null) {
                    if ((this.bitField0 & 16) == 16) {
                        this.touchEvents = Collections.unmodifiableList(this.touchEvents);
                        this.bitField0 &= -17;
                    }
                    session.touchEvents = this.touchEvents;
                } else {
                    session.touchEvents = repeatedFieldBuilderV3.build();
                }
                RepeatedFieldBuilderV3<SensorEvent, SensorEvent.Builder, SensorEventOrBuilder> repeatedFieldBuilderV4 = this.sensorEventsBuilder;
                if (repeatedFieldBuilderV4 == null) {
                    if ((this.bitField0 & 32) == 32) {
                        this.sensorEvents = Collections.unmodifiableList(this.sensorEvents);
                        this.bitField0 &= -33;
                    }
                    session.sensorEvents = this.sensorEvents;
                } else {
                    session.sensorEvents = repeatedFieldBuilderV4.build();
                }
                if ((i & 64) == 64) {
                    i2 |= 16;
                }
                session.touchAreaWidth = this.touchAreaWidth;
                if ((i & 128) == 128) {
                    i2 |= 32;
                }
                session.touchAreaHeight = this.touchAreaHeight;
                if ((i & 256) == 256) {
                    i2 |= 64;
                }
                session.type = this.type;
                RepeatedFieldBuilderV3<PhoneEvent, PhoneEvent.Builder, PhoneEventOrBuilder> repeatedFieldBuilderV5 = this.phoneEventsBuilder;
                if (repeatedFieldBuilderV5 == null) {
                    if ((this.bitField0 & 512) == 512) {
                        this.phoneEvents = Collections.unmodifiableList(this.phoneEvents);
                        this.bitField0 &= -513;
                    }
                    session.phoneEvents = this.phoneEvents;
                } else {
                    session.phoneEvents = repeatedFieldBuilderV5.build();
                }
                if ((i & 1024) == 1024) {
                    i2 |= 128;
                }
                session.deviceId = this.deviceId;
                session.bitField0 = i2;
                onBuilt();
                return session;
            }

            @Override // com.google.protobuf.GeneratedMessageV3.Builder, com.google.protobuf.AbstractMessage.Builder, com.google.protobuf.AbstractMessageLite.Builder
            /* JADX INFO: renamed from: clone */
            public Builder mo26clone() {
                return (Builder) super.mo26clone();
            }

            @Override // com.google.protobuf.GeneratedMessageV3.Builder, com.google.protobuf.Message.Builder
            public Builder setField(Descriptors.FieldDescriptor fieldDescriptor, Object obj) {
                return (Builder) super.setField(fieldDescriptor, obj);
            }

            @Override // com.google.protobuf.GeneratedMessageV3.Builder, com.google.protobuf.Message.Builder
            public Builder clearField(Descriptors.FieldDescriptor fieldDescriptor) {
                return (Builder) super.clearField(fieldDescriptor);
            }

            @Override // com.google.protobuf.GeneratedMessageV3.Builder, com.google.protobuf.AbstractMessage.Builder, com.google.protobuf.Message.Builder
            public Builder clearOneof(Descriptors.OneofDescriptor oneofDescriptor) {
                return (Builder) super.clearOneof(oneofDescriptor);
            }

            @Override // com.google.protobuf.GeneratedMessageV3.Builder, com.google.protobuf.Message.Builder
            public Builder setRepeatedField(Descriptors.FieldDescriptor fieldDescriptor, int i, Object obj) {
                return (Builder) super.setRepeatedField(fieldDescriptor, i, obj);
            }

            @Override // com.google.protobuf.GeneratedMessageV3.Builder, com.google.protobuf.Message.Builder
            public Builder addRepeatedField(Descriptors.FieldDescriptor fieldDescriptor, Object obj) {
                return (Builder) super.addRepeatedField(fieldDescriptor, obj);
            }

            @Override // com.google.protobuf.AbstractMessage.Builder, com.google.protobuf.Message.Builder
            public Builder mergeFrom(Message message) {
                if (message instanceof Session) {
                    return mergeFrom((Session) message);
                }
                super.mergeFrom(message);
                return this;
            }

            public Builder mergeFrom(Session session) {
                if (session == Session.getDefaultInstance()) {
                    return this;
                }
                if (session.hasStartTimestampMillis()) {
                    setStartTimestampMillis(session.getStartTimestampMillis());
                }
                if (session.hasDurationMillis()) {
                    setDurationMillis(session.getDurationMillis());
                }
                if (session.hasBuild()) {
                    this.bitField0 |= 4;
                    this.build = session.build;
                    onChanged();
                }
                if (session.hasResult()) {
                    setResult(session.getResult());
                }
                if (this.touchEventsBuilder == null) {
                    if (!session.touchEvents.isEmpty()) {
                        if (this.touchEvents.isEmpty()) {
                            this.touchEvents = session.touchEvents;
                            this.bitField0 &= -17;
                        } else {
                            ensureTouchEventsIsMutable();
                            this.touchEvents.addAll(session.touchEvents);
                        }
                        onChanged();
                    }
                } else if (!session.touchEvents.isEmpty()) {
                    if (this.touchEventsBuilder.isEmpty()) {
                        this.touchEventsBuilder.dispose();
                        this.touchEventsBuilder = null;
                        this.touchEvents = session.touchEvents;
                        this.bitField0 &= -17;
                        this.touchEventsBuilder = Session.alwaysUseFieldBuilders ? getTouchEventsFieldBuilder() : null;
                    } else {
                        this.touchEventsBuilder.addAllMessages(session.touchEvents);
                    }
                }
                if (this.sensorEventsBuilder == null) {
                    if (!session.sensorEvents.isEmpty()) {
                        if (this.sensorEvents.isEmpty()) {
                            this.sensorEvents = session.sensorEvents;
                            this.bitField0 &= -33;
                        } else {
                            ensureSensorEventsIsMutable();
                            this.sensorEvents.addAll(session.sensorEvents);
                        }
                        onChanged();
                    }
                } else if (!session.sensorEvents.isEmpty()) {
                    if (this.sensorEventsBuilder.isEmpty()) {
                        this.sensorEventsBuilder.dispose();
                        this.sensorEventsBuilder = null;
                        this.sensorEvents = session.sensorEvents;
                        this.bitField0 &= -33;
                        this.sensorEventsBuilder = Session.alwaysUseFieldBuilders ? getSensorEventsFieldBuilder() : null;
                    } else {
                        this.sensorEventsBuilder.addAllMessages(session.sensorEvents);
                    }
                }
                if (session.hasTouchAreaWidth()) {
                    setTouchAreaWidth(session.getTouchAreaWidth());
                }
                if (session.hasTouchAreaHeight()) {
                    setTouchAreaHeight(session.getTouchAreaHeight());
                }
                if (session.hasType()) {
                    setType(session.getType());
                }
                if (this.phoneEventsBuilder == null) {
                    if (!session.phoneEvents.isEmpty()) {
                        if (this.phoneEvents.isEmpty()) {
                            this.phoneEvents = session.phoneEvents;
                            this.bitField0 &= -513;
                        } else {
                            ensurePhoneEventsIsMutable();
                            this.phoneEvents.addAll(session.phoneEvents);
                        }
                        onChanged();
                    }
                } else if (!session.phoneEvents.isEmpty()) {
                    if (this.phoneEventsBuilder.isEmpty()) {
                        this.phoneEventsBuilder.dispose();
                        this.phoneEventsBuilder = null;
                        this.phoneEvents = session.phoneEvents;
                        this.bitField0 &= -513;
                        this.phoneEventsBuilder = Session.alwaysUseFieldBuilders ? getPhoneEventsFieldBuilder() : null;
                    } else {
                        this.phoneEventsBuilder.addAllMessages(session.phoneEvents);
                    }
                }
                if (session.hasDeviceId()) {
                    this.bitField0 |= 1024;
                    this.deviceId = session.deviceId;
                    onChanged();
                }
                mergeUnknownFields(session.unknownFields);
                onChanged();
                return this;
            }

            /* JADX WARN: Code duplicated, block: B:16:0x0021  */
            @Override // com.google.protobuf.AbstractMessage.Builder, com.google.protobuf.AbstractMessageLite.Builder, com.google.protobuf.MessageLite.Builder, com.google.protobuf.Message.Builder
            public Builder mergeFrom(CodedInputStream codedInputStream, ExtensionRegistryLite extensionRegistryLite) throws Throwable {
                Session session = null;
                try {
                    try {
                        Session partialFrom = Session.PARSER.parsePartialFrom(codedInputStream, extensionRegistryLite);
                        if (partialFrom != null) {
                            mergeFrom(partialFrom);
                        }
                        return this;
                    } catch (Throwable th) {
                        th = th;
                        if (session != null) {
                            mergeFrom(session);
                        }
                        throw th;
                    }
                } catch (InvalidProtocolBufferException e) {
                    Session session2 = (Session) e.getUnfinishedMessage();
                    try {
                        throw e.unwrapIOException();
                    } catch (Throwable th2) {
                        th = th2;
                        session = session2;
                        if (session != null) {
                            mergeFrom(session);
                        }
                        throw th;
                    }
                }
            }

            @Override // com.android.systemui.statusbar.phone.nano.TouchAnalyticsProto.SessionOrBuilder
            public boolean hasStartTimestampMillis() {
                return (this.bitField0 & 1) == 1;
            }

            @Override // com.android.systemui.statusbar.phone.nano.TouchAnalyticsProto.SessionOrBuilder
            public long getStartTimestampMillis() {
                return this.startTimestampMillis;
            }

            public Builder setStartTimestampMillis(long j) {
                this.bitField0 |= 1;
                this.startTimestampMillis = j;
                onChanged();
                return this;
            }

            public Builder clearStartTimestampMillis() {
                this.bitField0 &= -2;
                this.startTimestampMillis = 0L;
                onChanged();
                return this;
            }

            @Override // com.android.systemui.statusbar.phone.nano.TouchAnalyticsProto.SessionOrBuilder
            public boolean hasDurationMillis() {
                return (this.bitField0 & 2) == 2;
            }

            @Override // com.android.systemui.statusbar.phone.nano.TouchAnalyticsProto.SessionOrBuilder
            public long getDurationMillis() {
                return this.durationMillis;
            }

            public Builder setDurationMillis(long j) {
                this.bitField0 |= 2;
                this.durationMillis = j;
                onChanged();
                return this;
            }

            public Builder clearDurationMillis() {
                this.bitField0 &= -3;
                this.durationMillis = 0L;
                onChanged();
                return this;
            }

            @Override // com.android.systemui.statusbar.phone.nano.TouchAnalyticsProto.SessionOrBuilder
            public boolean hasBuild() {
                return (this.bitField0 & 4) == 4;
            }

            @Override // com.android.systemui.statusbar.phone.nano.TouchAnalyticsProto.SessionOrBuilder
            public String getBuild() {
                Object obj = this.build;
                if (!(obj instanceof String)) {
                    ByteString byteString = (ByteString) obj;
                    String stringUtf8 = byteString.toStringUtf8();
                    if (byteString.isValidUtf8()) {
                        this.build = stringUtf8;
                    }
                    return stringUtf8;
                }
                return (String) obj;
            }

            public Builder setBuild(String str) {
                if (str == null) {
                    throw new NullPointerException();
                }
                this.bitField0 |= 4;
                this.build = str;
                onChanged();
                return this;
            }

            @Override // com.android.systemui.statusbar.phone.nano.TouchAnalyticsProto.SessionOrBuilder
            public ByteString getBuildBytes() {
                Object obj = this.build;
                if (obj instanceof String) {
                    ByteString byteStringCopyFromUtf8 = ByteString.copyFromUtf8((String) obj);
                    this.build = byteStringCopyFromUtf8;
                    return byteStringCopyFromUtf8;
                }
                return (ByteString) obj;
            }

            public Builder setBuildBytes(ByteString byteString) {
                if (byteString == null) {
                    throw new NullPointerException();
                }
                this.bitField0 |= 4;
                this.build = byteString;
                onChanged();
                return this;
            }

            public Builder clearBuild() {
                this.bitField0 &= -5;
                this.build = Session.getDefaultInstance().getBuild();
                onChanged();
                return this;
            }

            @Override // com.android.systemui.statusbar.phone.nano.TouchAnalyticsProto.SessionOrBuilder
            public boolean hasResult() {
                return (this.bitField0 & 8) == 8;
            }

            @Override // com.android.systemui.statusbar.phone.nano.TouchAnalyticsProto.SessionOrBuilder
            public Result getResult() {
                Result resultValueOf = Result.valueOf(this.result);
                return resultValueOf == null ? Result.FAILURE : resultValueOf;
            }

            public Builder setResult(Result result) {
                if (result == null) {
                    throw new NullPointerException();
                }
                this.bitField0 |= 8;
                this.result = result.getNumber();
                onChanged();
                return this;
            }

            public Builder clearResult() {
                this.bitField0 &= -9;
                this.result = 0;
                onChanged();
                return this;
            }

            private void ensureTouchEventsIsMutable() {
                if ((this.bitField0 & 16) != 16) {
                    this.touchEvents = new ArrayList(this.touchEvents);
                    this.bitField0 |= 16;
                }
            }

            @Override // com.android.systemui.statusbar.phone.nano.TouchAnalyticsProto.SessionOrBuilder
            public List<TouchEvent> getTouchEventsList() {
                RepeatedFieldBuilderV3<TouchEvent, TouchEvent.Builder, TouchEventOrBuilder> repeatedFieldBuilderV3 = this.touchEventsBuilder;
                if (repeatedFieldBuilderV3 == null) {
                    return Collections.unmodifiableList(this.touchEvents);
                }
                return repeatedFieldBuilderV3.getMessageList();
            }

            @Override // com.android.systemui.statusbar.phone.nano.TouchAnalyticsProto.SessionOrBuilder
            public int getTouchEventsCount() {
                RepeatedFieldBuilderV3<TouchEvent, TouchEvent.Builder, TouchEventOrBuilder> repeatedFieldBuilderV3 = this.touchEventsBuilder;
                if (repeatedFieldBuilderV3 == null) {
                    return this.touchEvents.size();
                }
                return repeatedFieldBuilderV3.getCount();
            }

            @Override // com.android.systemui.statusbar.phone.nano.TouchAnalyticsProto.SessionOrBuilder
            public TouchEvent getTouchEvents(int i) {
                RepeatedFieldBuilderV3<TouchEvent, TouchEvent.Builder, TouchEventOrBuilder> repeatedFieldBuilderV3 = this.touchEventsBuilder;
                if (repeatedFieldBuilderV3 == null) {
                    return this.touchEvents.get(i);
                }
                return (TouchEvent) repeatedFieldBuilderV3.getMessage(i);
            }

            public Builder setTouchEvents(int i, TouchEvent touchEvent) {
                RepeatedFieldBuilderV3<TouchEvent, TouchEvent.Builder, TouchEventOrBuilder> repeatedFieldBuilderV3 = this.touchEventsBuilder;
                if (repeatedFieldBuilderV3 != null) {
                    repeatedFieldBuilderV3.setMessage(i, touchEvent);
                } else {
                    if (touchEvent == null) {
                        throw new NullPointerException();
                    }
                    ensureTouchEventsIsMutable();
                    this.touchEvents.set(i, touchEvent);
                    onChanged();
                }
                return this;
            }

            public Builder setTouchEvents(int i, TouchEvent.Builder builder) {
                RepeatedFieldBuilderV3<TouchEvent, TouchEvent.Builder, TouchEventOrBuilder> repeatedFieldBuilderV3 = this.touchEventsBuilder;
                if (repeatedFieldBuilderV3 == null) {
                    ensureTouchEventsIsMutable();
                    this.touchEvents.set(i, builder.build());
                    onChanged();
                } else {
                    repeatedFieldBuilderV3.setMessage(i, builder.build());
                }
                return this;
            }

            public Builder addTouchEvents(TouchEvent touchEvent) {
                RepeatedFieldBuilderV3<TouchEvent, TouchEvent.Builder, TouchEventOrBuilder> repeatedFieldBuilderV3 = this.touchEventsBuilder;
                if (repeatedFieldBuilderV3 != null) {
                    repeatedFieldBuilderV3.addMessage(touchEvent);
                } else {
                    if (touchEvent == null) {
                        throw new NullPointerException();
                    }
                    ensureTouchEventsIsMutable();
                    this.touchEvents.add(touchEvent);
                    onChanged();
                }
                return this;
            }

            public Builder addTouchEvents(int i, TouchEvent touchEvent) {
                RepeatedFieldBuilderV3<TouchEvent, TouchEvent.Builder, TouchEventOrBuilder> repeatedFieldBuilderV3 = this.touchEventsBuilder;
                if (repeatedFieldBuilderV3 != null) {
                    repeatedFieldBuilderV3.addMessage(i, touchEvent);
                } else {
                    if (touchEvent == null) {
                        throw new NullPointerException();
                    }
                    ensureTouchEventsIsMutable();
                    this.touchEvents.add(i, touchEvent);
                    onChanged();
                }
                return this;
            }

            public Builder addTouchEvents(TouchEvent.Builder builder) {
                RepeatedFieldBuilderV3<TouchEvent, TouchEvent.Builder, TouchEventOrBuilder> repeatedFieldBuilderV3 = this.touchEventsBuilder;
                if (repeatedFieldBuilderV3 == null) {
                    ensureTouchEventsIsMutable();
                    this.touchEvents.add(builder.build());
                    onChanged();
                } else {
                    repeatedFieldBuilderV3.addMessage(builder.build());
                }
                return this;
            }

            public Builder addTouchEvents(int i, TouchEvent.Builder builder) {
                RepeatedFieldBuilderV3<TouchEvent, TouchEvent.Builder, TouchEventOrBuilder> repeatedFieldBuilderV3 = this.touchEventsBuilder;
                if (repeatedFieldBuilderV3 == null) {
                    ensureTouchEventsIsMutable();
                    this.touchEvents.add(i, builder.build());
                    onChanged();
                } else {
                    repeatedFieldBuilderV3.addMessage(i, builder.build());
                }
                return this;
            }

            public Builder addAllTouchEvents(Iterable<? extends TouchEvent> iterable) {
                RepeatedFieldBuilderV3<TouchEvent, TouchEvent.Builder, TouchEventOrBuilder> repeatedFieldBuilderV3 = this.touchEventsBuilder;
                if (repeatedFieldBuilderV3 == null) {
                    ensureTouchEventsIsMutable();
                    AbstractMessageLite.Builder.addAll((Iterable) iterable, (List) this.touchEvents);
                    onChanged();
                } else {
                    repeatedFieldBuilderV3.addAllMessages(iterable);
                }
                return this;
            }

            public Builder clearTouchEvents() {
                RepeatedFieldBuilderV3<TouchEvent, TouchEvent.Builder, TouchEventOrBuilder> repeatedFieldBuilderV3 = this.touchEventsBuilder;
                if (repeatedFieldBuilderV3 == null) {
                    this.touchEvents = Collections.emptyList();
                    this.bitField0 &= -17;
                    onChanged();
                } else {
                    repeatedFieldBuilderV3.clear();
                }
                return this;
            }

            public Builder removeTouchEvents(int i) {
                RepeatedFieldBuilderV3<TouchEvent, TouchEvent.Builder, TouchEventOrBuilder> repeatedFieldBuilderV3 = this.touchEventsBuilder;
                if (repeatedFieldBuilderV3 == null) {
                    ensureTouchEventsIsMutable();
                    this.touchEvents.remove(i);
                    onChanged();
                } else {
                    repeatedFieldBuilderV3.remove(i);
                }
                return this;
            }

            public TouchEvent.Builder getTouchEventsBuilder(int i) {
                return (TouchEvent.Builder) getTouchEventsFieldBuilder().getBuilder(i);
            }

            @Override // com.android.systemui.statusbar.phone.nano.TouchAnalyticsProto.SessionOrBuilder
            public TouchEventOrBuilder getTouchEventsOrBuilder(int i) {
                RepeatedFieldBuilderV3<TouchEvent, TouchEvent.Builder, TouchEventOrBuilder> repeatedFieldBuilderV3 = this.touchEventsBuilder;
                if (repeatedFieldBuilderV3 == null) {
                    return this.touchEvents.get(i);
                }
                return (TouchEventOrBuilder) repeatedFieldBuilderV3.getMessageOrBuilder(i);
            }

            @Override // com.android.systemui.statusbar.phone.nano.TouchAnalyticsProto.SessionOrBuilder
            public List<? extends TouchEventOrBuilder> getTouchEventsOrBuilderList() {
                RepeatedFieldBuilderV3<TouchEvent, TouchEvent.Builder, TouchEventOrBuilder> repeatedFieldBuilderV3 = this.touchEventsBuilder;
                if (repeatedFieldBuilderV3 != null) {
                    return repeatedFieldBuilderV3.getMessageOrBuilderList();
                }
                return Collections.unmodifiableList(this.touchEvents);
            }

            public TouchEvent.Builder addTouchEventsBuilder() {
                return (TouchEvent.Builder) getTouchEventsFieldBuilder().addBuilder(TouchEvent.getDefaultInstance());
            }

            public TouchEvent.Builder addTouchEventsBuilder(int i) {
                return (TouchEvent.Builder) getTouchEventsFieldBuilder().addBuilder(i, TouchEvent.getDefaultInstance());
            }

            public List<TouchEvent.Builder> getTouchEventsBuilderList() {
                return getTouchEventsFieldBuilder().getBuilderList();
            }

            private RepeatedFieldBuilderV3<TouchEvent, TouchEvent.Builder, TouchEventOrBuilder> getTouchEventsFieldBuilder() {
                if (this.touchEventsBuilder == null) {
                    this.touchEventsBuilder = new RepeatedFieldBuilderV3<>(this.touchEvents, (this.bitField0 & 16) == 16, getParentForChildren(), isClean());
                    this.touchEvents = null;
                }
                return this.touchEventsBuilder;
            }

            private void ensureSensorEventsIsMutable() {
                if ((this.bitField0 & 32) != 32) {
                    this.sensorEvents = new ArrayList(this.sensorEvents);
                    this.bitField0 |= 32;
                }
            }

            @Override // com.android.systemui.statusbar.phone.nano.TouchAnalyticsProto.SessionOrBuilder
            public List<SensorEvent> getSensorEventsList() {
                RepeatedFieldBuilderV3<SensorEvent, SensorEvent.Builder, SensorEventOrBuilder> repeatedFieldBuilderV3 = this.sensorEventsBuilder;
                if (repeatedFieldBuilderV3 == null) {
                    return Collections.unmodifiableList(this.sensorEvents);
                }
                return repeatedFieldBuilderV3.getMessageList();
            }

            @Override // com.android.systemui.statusbar.phone.nano.TouchAnalyticsProto.SessionOrBuilder
            public int getSensorEventsCount() {
                RepeatedFieldBuilderV3<SensorEvent, SensorEvent.Builder, SensorEventOrBuilder> repeatedFieldBuilderV3 = this.sensorEventsBuilder;
                if (repeatedFieldBuilderV3 == null) {
                    return this.sensorEvents.size();
                }
                return repeatedFieldBuilderV3.getCount();
            }

            @Override // com.android.systemui.statusbar.phone.nano.TouchAnalyticsProto.SessionOrBuilder
            public SensorEvent getSensorEvents(int i) {
                RepeatedFieldBuilderV3<SensorEvent, SensorEvent.Builder, SensorEventOrBuilder> repeatedFieldBuilderV3 = this.sensorEventsBuilder;
                if (repeatedFieldBuilderV3 == null) {
                    return this.sensorEvents.get(i);
                }
                return (SensorEvent) repeatedFieldBuilderV3.getMessage(i);
            }

            public Builder setSensorEvents(int i, SensorEvent sensorEvent) {
                RepeatedFieldBuilderV3<SensorEvent, SensorEvent.Builder, SensorEventOrBuilder> repeatedFieldBuilderV3 = this.sensorEventsBuilder;
                if (repeatedFieldBuilderV3 != null) {
                    repeatedFieldBuilderV3.setMessage(i, sensorEvent);
                } else {
                    if (sensorEvent == null) {
                        throw new NullPointerException();
                    }
                    ensureSensorEventsIsMutable();
                    this.sensorEvents.set(i, sensorEvent);
                    onChanged();
                }
                return this;
            }

            public Builder setSensorEvents(int i, SensorEvent.Builder builder) {
                RepeatedFieldBuilderV3<SensorEvent, SensorEvent.Builder, SensorEventOrBuilder> repeatedFieldBuilderV3 = this.sensorEventsBuilder;
                if (repeatedFieldBuilderV3 == null) {
                    ensureSensorEventsIsMutable();
                    this.sensorEvents.set(i, builder.build());
                    onChanged();
                } else {
                    repeatedFieldBuilderV3.setMessage(i, builder.build());
                }
                return this;
            }

            public Builder addSensorEvents(SensorEvent sensorEvent) {
                RepeatedFieldBuilderV3<SensorEvent, SensorEvent.Builder, SensorEventOrBuilder> repeatedFieldBuilderV3 = this.sensorEventsBuilder;
                if (repeatedFieldBuilderV3 != null) {
                    repeatedFieldBuilderV3.addMessage(sensorEvent);
                } else {
                    if (sensorEvent == null) {
                        throw new NullPointerException();
                    }
                    ensureSensorEventsIsMutable();
                    this.sensorEvents.add(sensorEvent);
                    onChanged();
                }
                return this;
            }

            public Builder addSensorEvents(int i, SensorEvent sensorEvent) {
                RepeatedFieldBuilderV3<SensorEvent, SensorEvent.Builder, SensorEventOrBuilder> repeatedFieldBuilderV3 = this.sensorEventsBuilder;
                if (repeatedFieldBuilderV3 != null) {
                    repeatedFieldBuilderV3.addMessage(i, sensorEvent);
                } else {
                    if (sensorEvent == null) {
                        throw new NullPointerException();
                    }
                    ensureSensorEventsIsMutable();
                    this.sensorEvents.add(i, sensorEvent);
                    onChanged();
                }
                return this;
            }

            public Builder addSensorEvents(SensorEvent.Builder builder) {
                RepeatedFieldBuilderV3<SensorEvent, SensorEvent.Builder, SensorEventOrBuilder> repeatedFieldBuilderV3 = this.sensorEventsBuilder;
                if (repeatedFieldBuilderV3 == null) {
                    ensureSensorEventsIsMutable();
                    this.sensorEvents.add(builder.build());
                    onChanged();
                } else {
                    repeatedFieldBuilderV3.addMessage(builder.build());
                }
                return this;
            }

            public Builder addSensorEvents(int i, SensorEvent.Builder builder) {
                RepeatedFieldBuilderV3<SensorEvent, SensorEvent.Builder, SensorEventOrBuilder> repeatedFieldBuilderV3 = this.sensorEventsBuilder;
                if (repeatedFieldBuilderV3 == null) {
                    ensureSensorEventsIsMutable();
                    this.sensorEvents.add(i, builder.build());
                    onChanged();
                } else {
                    repeatedFieldBuilderV3.addMessage(i, builder.build());
                }
                return this;
            }

            public Builder addAllSensorEvents(Iterable<? extends SensorEvent> iterable) {
                RepeatedFieldBuilderV3<SensorEvent, SensorEvent.Builder, SensorEventOrBuilder> repeatedFieldBuilderV3 = this.sensorEventsBuilder;
                if (repeatedFieldBuilderV3 == null) {
                    ensureSensorEventsIsMutable();
                    AbstractMessageLite.Builder.addAll((Iterable) iterable, (List) this.sensorEvents);
                    onChanged();
                } else {
                    repeatedFieldBuilderV3.addAllMessages(iterable);
                }
                return this;
            }

            public Builder clearSensorEvents() {
                RepeatedFieldBuilderV3<SensorEvent, SensorEvent.Builder, SensorEventOrBuilder> repeatedFieldBuilderV3 = this.sensorEventsBuilder;
                if (repeatedFieldBuilderV3 == null) {
                    this.sensorEvents = Collections.emptyList();
                    this.bitField0 &= -33;
                    onChanged();
                } else {
                    repeatedFieldBuilderV3.clear();
                }
                return this;
            }

            public Builder removeSensorEvents(int i) {
                RepeatedFieldBuilderV3<SensorEvent, SensorEvent.Builder, SensorEventOrBuilder> repeatedFieldBuilderV3 = this.sensorEventsBuilder;
                if (repeatedFieldBuilderV3 == null) {
                    ensureSensorEventsIsMutable();
                    this.sensorEvents.remove(i);
                    onChanged();
                } else {
                    repeatedFieldBuilderV3.remove(i);
                }
                return this;
            }

            public SensorEvent.Builder getSensorEventsBuilder(int i) {
                return (SensorEvent.Builder) getSensorEventsFieldBuilder().getBuilder(i);
            }

            @Override // com.android.systemui.statusbar.phone.nano.TouchAnalyticsProto.SessionOrBuilder
            public SensorEventOrBuilder getSensorEventsOrBuilder(int i) {
                RepeatedFieldBuilderV3<SensorEvent, SensorEvent.Builder, SensorEventOrBuilder> repeatedFieldBuilderV3 = this.sensorEventsBuilder;
                if (repeatedFieldBuilderV3 == null) {
                    return this.sensorEvents.get(i);
                }
                return (SensorEventOrBuilder) repeatedFieldBuilderV3.getMessageOrBuilder(i);
            }

            @Override // com.android.systemui.statusbar.phone.nano.TouchAnalyticsProto.SessionOrBuilder
            public List<? extends SensorEventOrBuilder> getSensorEventsOrBuilderList() {
                RepeatedFieldBuilderV3<SensorEvent, SensorEvent.Builder, SensorEventOrBuilder> repeatedFieldBuilderV3 = this.sensorEventsBuilder;
                if (repeatedFieldBuilderV3 != null) {
                    return repeatedFieldBuilderV3.getMessageOrBuilderList();
                }
                return Collections.unmodifiableList(this.sensorEvents);
            }

            public SensorEvent.Builder addSensorEventsBuilder() {
                return (SensorEvent.Builder) getSensorEventsFieldBuilder().addBuilder(SensorEvent.getDefaultInstance());
            }

            public SensorEvent.Builder addSensorEventsBuilder(int i) {
                return (SensorEvent.Builder) getSensorEventsFieldBuilder().addBuilder(i, SensorEvent.getDefaultInstance());
            }

            public List<SensorEvent.Builder> getSensorEventsBuilderList() {
                return getSensorEventsFieldBuilder().getBuilderList();
            }

            private RepeatedFieldBuilderV3<SensorEvent, SensorEvent.Builder, SensorEventOrBuilder> getSensorEventsFieldBuilder() {
                if (this.sensorEventsBuilder == null) {
                    this.sensorEventsBuilder = new RepeatedFieldBuilderV3<>(this.sensorEvents, (this.bitField0 & 32) == 32, getParentForChildren(), isClean());
                    this.sensorEvents = null;
                }
                return this.sensorEventsBuilder;
            }

            @Override // com.android.systemui.statusbar.phone.nano.TouchAnalyticsProto.SessionOrBuilder
            public boolean hasTouchAreaWidth() {
                return (this.bitField0 & 64) == 64;
            }

            @Override // com.android.systemui.statusbar.phone.nano.TouchAnalyticsProto.SessionOrBuilder
            public int getTouchAreaWidth() {
                return this.touchAreaWidth;
            }

            public Builder setTouchAreaWidth(int i) {
                this.bitField0 |= 64;
                this.touchAreaWidth = i;
                onChanged();
                return this;
            }

            public Builder clearTouchAreaWidth() {
                this.bitField0 &= -65;
                this.touchAreaWidth = 0;
                onChanged();
                return this;
            }

            @Override // com.android.systemui.statusbar.phone.nano.TouchAnalyticsProto.SessionOrBuilder
            public boolean hasTouchAreaHeight() {
                return (this.bitField0 & 128) == 128;
            }

            @Override // com.android.systemui.statusbar.phone.nano.TouchAnalyticsProto.SessionOrBuilder
            public int getTouchAreaHeight() {
                return this.touchAreaHeight;
            }

            public Builder setTouchAreaHeight(int i) {
                this.bitField0 |= 128;
                this.touchAreaHeight = i;
                onChanged();
                return this;
            }

            public Builder clearTouchAreaHeight() {
                this.bitField0 &= -129;
                this.touchAreaHeight = 0;
                onChanged();
                return this;
            }

            @Override // com.android.systemui.statusbar.phone.nano.TouchAnalyticsProto.SessionOrBuilder
            public boolean hasType() {
                return (this.bitField0 & 256) == 256;
            }

            @Override // com.android.systemui.statusbar.phone.nano.TouchAnalyticsProto.SessionOrBuilder
            public Type getType() {
                Type typeValueOf = Type.valueOf(this.type);
                return typeValueOf == null ? Type.RESERVED_1 : typeValueOf;
            }

            public Builder setType(Type type) {
                if (type == null) {
                    throw new NullPointerException();
                }
                this.bitField0 |= 256;
                this.type = type.getNumber();
                onChanged();
                return this;
            }

            public Builder clearType() {
                this.bitField0 &= -257;
                this.type = 0;
                onChanged();
                return this;
            }

            private void ensurePhoneEventsIsMutable() {
                if ((this.bitField0 & 512) != 512) {
                    this.phoneEvents = new ArrayList(this.phoneEvents);
                    this.bitField0 |= 512;
                }
            }

            @Override // com.android.systemui.statusbar.phone.nano.TouchAnalyticsProto.SessionOrBuilder
            public List<PhoneEvent> getPhoneEventsList() {
                RepeatedFieldBuilderV3<PhoneEvent, PhoneEvent.Builder, PhoneEventOrBuilder> repeatedFieldBuilderV3 = this.phoneEventsBuilder;
                if (repeatedFieldBuilderV3 == null) {
                    return Collections.unmodifiableList(this.phoneEvents);
                }
                return repeatedFieldBuilderV3.getMessageList();
            }

            @Override // com.android.systemui.statusbar.phone.nano.TouchAnalyticsProto.SessionOrBuilder
            public int getPhoneEventsCount() {
                RepeatedFieldBuilderV3<PhoneEvent, PhoneEvent.Builder, PhoneEventOrBuilder> repeatedFieldBuilderV3 = this.phoneEventsBuilder;
                if (repeatedFieldBuilderV3 == null) {
                    return this.phoneEvents.size();
                }
                return repeatedFieldBuilderV3.getCount();
            }

            @Override // com.android.systemui.statusbar.phone.nano.TouchAnalyticsProto.SessionOrBuilder
            public PhoneEvent getPhoneEvents(int i) {
                RepeatedFieldBuilderV3<PhoneEvent, PhoneEvent.Builder, PhoneEventOrBuilder> repeatedFieldBuilderV3 = this.phoneEventsBuilder;
                if (repeatedFieldBuilderV3 == null) {
                    return this.phoneEvents.get(i);
                }
                return (PhoneEvent) repeatedFieldBuilderV3.getMessage(i);
            }

            public Builder setPhoneEvents(int i, PhoneEvent phoneEvent) {
                RepeatedFieldBuilderV3<PhoneEvent, PhoneEvent.Builder, PhoneEventOrBuilder> repeatedFieldBuilderV3 = this.phoneEventsBuilder;
                if (repeatedFieldBuilderV3 != null) {
                    repeatedFieldBuilderV3.setMessage(i, phoneEvent);
                } else {
                    if (phoneEvent == null) {
                        throw new NullPointerException();
                    }
                    ensurePhoneEventsIsMutable();
                    this.phoneEvents.set(i, phoneEvent);
                    onChanged();
                }
                return this;
            }

            public Builder setPhoneEvents(int i, PhoneEvent.Builder builder) {
                RepeatedFieldBuilderV3<PhoneEvent, PhoneEvent.Builder, PhoneEventOrBuilder> repeatedFieldBuilderV3 = this.phoneEventsBuilder;
                if (repeatedFieldBuilderV3 == null) {
                    ensurePhoneEventsIsMutable();
                    this.phoneEvents.set(i, builder.build());
                    onChanged();
                } else {
                    repeatedFieldBuilderV3.setMessage(i, builder.build());
                }
                return this;
            }

            public Builder addPhoneEvents(PhoneEvent phoneEvent) {
                RepeatedFieldBuilderV3<PhoneEvent, PhoneEvent.Builder, PhoneEventOrBuilder> repeatedFieldBuilderV3 = this.phoneEventsBuilder;
                if (repeatedFieldBuilderV3 != null) {
                    repeatedFieldBuilderV3.addMessage(phoneEvent);
                } else {
                    if (phoneEvent == null) {
                        throw new NullPointerException();
                    }
                    ensurePhoneEventsIsMutable();
                    this.phoneEvents.add(phoneEvent);
                    onChanged();
                }
                return this;
            }

            public Builder addPhoneEvents(int i, PhoneEvent phoneEvent) {
                RepeatedFieldBuilderV3<PhoneEvent, PhoneEvent.Builder, PhoneEventOrBuilder> repeatedFieldBuilderV3 = this.phoneEventsBuilder;
                if (repeatedFieldBuilderV3 != null) {
                    repeatedFieldBuilderV3.addMessage(i, phoneEvent);
                } else {
                    if (phoneEvent == null) {
                        throw new NullPointerException();
                    }
                    ensurePhoneEventsIsMutable();
                    this.phoneEvents.add(i, phoneEvent);
                    onChanged();
                }
                return this;
            }

            public Builder addPhoneEvents(PhoneEvent.Builder builder) {
                RepeatedFieldBuilderV3<PhoneEvent, PhoneEvent.Builder, PhoneEventOrBuilder> repeatedFieldBuilderV3 = this.phoneEventsBuilder;
                if (repeatedFieldBuilderV3 == null) {
                    ensurePhoneEventsIsMutable();
                    this.phoneEvents.add(builder.build());
                    onChanged();
                } else {
                    repeatedFieldBuilderV3.addMessage(builder.build());
                }
                return this;
            }

            public Builder addPhoneEvents(int i, PhoneEvent.Builder builder) {
                RepeatedFieldBuilderV3<PhoneEvent, PhoneEvent.Builder, PhoneEventOrBuilder> repeatedFieldBuilderV3 = this.phoneEventsBuilder;
                if (repeatedFieldBuilderV3 == null) {
                    ensurePhoneEventsIsMutable();
                    this.phoneEvents.add(i, builder.build());
                    onChanged();
                } else {
                    repeatedFieldBuilderV3.addMessage(i, builder.build());
                }
                return this;
            }

            public Builder addAllPhoneEvents(Iterable<? extends PhoneEvent> iterable) {
                RepeatedFieldBuilderV3<PhoneEvent, PhoneEvent.Builder, PhoneEventOrBuilder> repeatedFieldBuilderV3 = this.phoneEventsBuilder;
                if (repeatedFieldBuilderV3 == null) {
                    ensurePhoneEventsIsMutable();
                    AbstractMessageLite.Builder.addAll((Iterable) iterable, (List) this.phoneEvents);
                    onChanged();
                } else {
                    repeatedFieldBuilderV3.addAllMessages(iterable);
                }
                return this;
            }

            public Builder clearPhoneEvents() {
                RepeatedFieldBuilderV3<PhoneEvent, PhoneEvent.Builder, PhoneEventOrBuilder> repeatedFieldBuilderV3 = this.phoneEventsBuilder;
                if (repeatedFieldBuilderV3 == null) {
                    this.phoneEvents = Collections.emptyList();
                    this.bitField0 &= -513;
                    onChanged();
                } else {
                    repeatedFieldBuilderV3.clear();
                }
                return this;
            }

            public Builder removePhoneEvents(int i) {
                RepeatedFieldBuilderV3<PhoneEvent, PhoneEvent.Builder, PhoneEventOrBuilder> repeatedFieldBuilderV3 = this.phoneEventsBuilder;
                if (repeatedFieldBuilderV3 == null) {
                    ensurePhoneEventsIsMutable();
                    this.phoneEvents.remove(i);
                    onChanged();
                } else {
                    repeatedFieldBuilderV3.remove(i);
                }
                return this;
            }

            public PhoneEvent.Builder getPhoneEventsBuilder(int i) {
                return (PhoneEvent.Builder) getPhoneEventsFieldBuilder().getBuilder(i);
            }

            @Override // com.android.systemui.statusbar.phone.nano.TouchAnalyticsProto.SessionOrBuilder
            public PhoneEventOrBuilder getPhoneEventsOrBuilder(int i) {
                RepeatedFieldBuilderV3<PhoneEvent, PhoneEvent.Builder, PhoneEventOrBuilder> repeatedFieldBuilderV3 = this.phoneEventsBuilder;
                if (repeatedFieldBuilderV3 == null) {
                    return this.phoneEvents.get(i);
                }
                return (PhoneEventOrBuilder) repeatedFieldBuilderV3.getMessageOrBuilder(i);
            }

            @Override // com.android.systemui.statusbar.phone.nano.TouchAnalyticsProto.SessionOrBuilder
            public List<? extends PhoneEventOrBuilder> getPhoneEventsOrBuilderList() {
                RepeatedFieldBuilderV3<PhoneEvent, PhoneEvent.Builder, PhoneEventOrBuilder> repeatedFieldBuilderV3 = this.phoneEventsBuilder;
                if (repeatedFieldBuilderV3 != null) {
                    return repeatedFieldBuilderV3.getMessageOrBuilderList();
                }
                return Collections.unmodifiableList(this.phoneEvents);
            }

            public PhoneEvent.Builder addPhoneEventsBuilder() {
                return (PhoneEvent.Builder) getPhoneEventsFieldBuilder().addBuilder(PhoneEvent.getDefaultInstance());
            }

            public PhoneEvent.Builder addPhoneEventsBuilder(int i) {
                return (PhoneEvent.Builder) getPhoneEventsFieldBuilder().addBuilder(i, PhoneEvent.getDefaultInstance());
            }

            public List<PhoneEvent.Builder> getPhoneEventsBuilderList() {
                return getPhoneEventsFieldBuilder().getBuilderList();
            }

            private RepeatedFieldBuilderV3<PhoneEvent, PhoneEvent.Builder, PhoneEventOrBuilder> getPhoneEventsFieldBuilder() {
                if (this.phoneEventsBuilder == null) {
                    this.phoneEventsBuilder = new RepeatedFieldBuilderV3<>(this.phoneEvents, (this.bitField0 & 512) == 512, getParentForChildren(), isClean());
                    this.phoneEvents = null;
                }
                return this.phoneEventsBuilder;
            }

            @Override // com.android.systemui.statusbar.phone.nano.TouchAnalyticsProto.SessionOrBuilder
            public boolean hasDeviceId() {
                return (this.bitField0 & 1024) == 1024;
            }

            @Override // com.android.systemui.statusbar.phone.nano.TouchAnalyticsProto.SessionOrBuilder
            public String getDeviceId() {
                Object obj = this.deviceId;
                if (!(obj instanceof String)) {
                    ByteString byteString = (ByteString) obj;
                    String stringUtf8 = byteString.toStringUtf8();
                    if (byteString.isValidUtf8()) {
                        this.deviceId = stringUtf8;
                    }
                    return stringUtf8;
                }
                return (String) obj;
            }

            public Builder setDeviceId(String str) {
                if (str == null) {
                    throw new NullPointerException();
                }
                this.bitField0 |= 1024;
                this.deviceId = str;
                onChanged();
                return this;
            }

            @Override // com.android.systemui.statusbar.phone.nano.TouchAnalyticsProto.SessionOrBuilder
            public ByteString getDeviceIdBytes() {
                Object obj = this.deviceId;
                if (obj instanceof String) {
                    ByteString byteStringCopyFromUtf8 = ByteString.copyFromUtf8((String) obj);
                    this.deviceId = byteStringCopyFromUtf8;
                    return byteStringCopyFromUtf8;
                }
                return (ByteString) obj;
            }

            public Builder setDeviceIdBytes(ByteString byteString) {
                if (byteString == null) {
                    throw new NullPointerException();
                }
                this.bitField0 |= 1024;
                this.deviceId = byteString;
                onChanged();
                return this;
            }

            public Builder clearDeviceId() {
                this.bitField0 &= -1025;
                this.deviceId = Session.getDefaultInstance().getDeviceId();
                onChanged();
                return this;
            }

            @Override // com.google.protobuf.GeneratedMessageV3.Builder, com.google.protobuf.Message.Builder
            public final Builder setUnknownFields(UnknownFieldSet unknownFieldSet) {
                return (Builder) super.setUnknownFields(unknownFieldSet);
            }

            @Override // com.google.protobuf.GeneratedMessageV3.Builder, com.google.protobuf.AbstractMessage.Builder, com.google.protobuf.Message.Builder
            public final Builder mergeUnknownFields(UnknownFieldSet unknownFieldSet) {
                return (Builder) super.mergeUnknownFields(unknownFieldSet);
            }
        }
    }
}
